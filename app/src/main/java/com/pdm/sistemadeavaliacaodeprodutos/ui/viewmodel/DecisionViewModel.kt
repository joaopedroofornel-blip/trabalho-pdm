package com.pdm.sistemadeavaliacaodeprodutos.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pdm.sistemadeavaliacaodeprodutos.data.model.AhpResult
import com.pdm.sistemadeavaliacaodeprodutos.data.model.CategoryData
import com.pdm.sistemadeavaliacaodeprodutos.data.model.DecisionResult
import com.pdm.sistemadeavaliacaodeprodutos.data.model.PairwiseComparison
import com.pdm.sistemadeavaliacaodeprodutos.data.model.Product
import com.pdm.sistemadeavaliacaodeprodutos.data.repository.DecisionRepository
import com.pdm.sistemadeavaliacaodeprodutos.domain.engine.AhpEngine
import com.pdm.sistemadeavaliacaodeprodutos.domain.engine.AhpScale
import com.pdm.sistemadeavaliacaodeprodutos.domain.engine.TopsisEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Estado do carregamento das categorias (Idle, Loading, Success, Error). */
sealed interface UiState {
    data object Idle : UiState
    data object Loading : UiState
    data class Success(val categories: List<CategoryData>) : UiState
    data class Error(val message: String) : UiState
}

/**
 * Estado da tela de pesos AHP.
 * positions: posição do slider (-8..8) de cada par (i, j) com i < j.
 * result: pesos, λmax, IC e RC recalculados a cada mudança.
 */
data class AhpUiState(
    val category: CategoryData? = null,
    val pairs: List<Pair<Int, Int>> = emptyList(),
    val positions: Map<Pair<Int, Int>, Int> = emptyMap(),
    val result: AhpResult? = null
) {
    /** RC <= 0,10: só então o botão "Continuar" fica habilitado. */
    val canProceed: Boolean get() = result?.isConsistent == true
}

/**
 * Estado da tela de avaliação dos produtos.
 * selectedIds: produtos escolhidos para comparar (mínimo 2).
 * inputs: texto digitado, por produto e critério.
 */
data class EvaluationUiState(
    val category: CategoryData? = null,
    val selectedIds: Set<String> = emptySet(),
    val inputs: Map<String, Map<String, String>> = emptyMap()
) {
    fun parsed(productId: String, criterionId: String): Double? =
        parseDecimal(inputs[productId]?.get(criterionId).orEmpty())

    fun isFieldValid(productId: String, criterionId: String): Boolean =
        (parsed(productId, criterionId) ?: -1.0) > 0.0

    /** Produtos escolhidos, já com os valores digitados pelo usuário. */
    val selectedProducts: List<Product>
        get() {
            val cat = category ?: return emptyList()
            return cat.products.filter { it.id in selectedIds }.map { p ->
                p.copy(values = cat.criteria.associate { c -> c.id to (parsed(p.id, c.id) ?: 0.0) })
            }
        }

    /** Pelo menos 2 produtos e todos os campos dos escolhidos preenchidos com números > 0. */
    val canProceed: Boolean
        get() {
            val cat = category ?: return false
            val chosen = cat.products.filter { it.id in selectedIds }
            return chosen.size >= 2 && chosen.all { p -> cat.criteria.all { c -> isFieldValid(p.id, c.id) } }
        }
}

class DecisionViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DecisionRepository(application)
    private val ahpEngine = AhpEngine()
    private val topsisEngine = TopsisEngine()

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _ahpState = MutableStateFlow(AhpUiState())
    val ahpState: StateFlow<AhpUiState> = _ahpState.asStateFlow()

    private val _evaluationState = MutableStateFlow(EvaluationUiState())
    val evaluationState: StateFlow<EvaluationUiState> = _evaluationState.asStateFlow()

    private val _results = MutableStateFlow<List<DecisionResult>>(emptyList())
    /** Ranking final (ordenado por CC_i decrescente). Vazio até o usuário tocar em "Processar". */
    val results: StateFlow<List<DecisionResult>> = _results.asStateFlow()

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadCategories()
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun loadCategories() {
        _uiState.value = UiState.Loading
        _errorMessage.value = null
        viewModelScope.launch {
            repository.getCategories().fold(
                onSuccess = { list ->
                    if (list.isEmpty()) {
                        val msg = "Nenhuma categoria encontrada."
                        _uiState.value = UiState.Error(msg)
                        _errorMessage.value = msg
                    } else {
                        _uiState.value = UiState.Success(list)
                    }
                },
                onFailure = { throwable ->
                    val msg = throwable.message ?: "Erro ao carregar os dados."
                    _uiState.value = UiState.Error(msg)
                    _errorMessage.value = msg
                }
            )
        }
    }

    /** Chamado ao tocar em "Iniciar Avaliação": zera o fluxo e preenche tudo com os valores padrão da categoria. */
    fun startEvaluation(category: CategoryData) {
        _errorMessage.value = null
        val n = category.criteria.size
        val pairs = buildList {
            for (i in 0 until n) for (j in i + 1 until n) add(i to j)
        }
        val defaults = mutableMapOf<Pair<Int, Int>, Int>()
        category.pairwiseComparisons.forEach { c ->
            val a = c.criterionAIndex
            val b = c.criterionBIndex
            if (a == b || a !in 0 until n || b !in 0 until n) return@forEach
            if (a < b) defaults[a to b] = AhpScale.valueToPosition(c.value)
            else defaults[b to a] = AhpScale.valueToPosition(1.0 / c.value)
        }
        val positions = pairs.associateWith { defaults[it] ?: 0 }
        _ahpState.value = AhpUiState(
            category = category,
            pairs = pairs,
            positions = positions,
            result = calculate(n, positions)
        )

        _evaluationState.value = EvaluationUiState(
            category = category,
            selectedIds = category.products.map { it.id }.toSet(),
            inputs = category.products.associate { p ->
                p.id to category.criteria.associate { c -> c.id to formatNumber(p.values[c.id] ?: 0.0) }
            }
        )
        _results.value = emptyList()
    }

    /** Chamado a cada movimento de slider: atualiza a posição e recalcula pesos e RC na hora. */
    fun onPositionChange(pair: Pair<Int, Int>, position: Int) {
        val current = _ahpState.value
        val category = current.category ?: return
        val positions = current.positions + (pair to position.coerceIn(AhpScale.MIN_POSITION, AhpScale.MAX_POSITION))
        _ahpState.value = current.copy(
            positions = positions,
            result = calculate(category.criteria.size, positions)
        )
    }

    /** Marca ou desmarca um produto para a comparação. */
    fun toggleProduct(productId: String) {
        _evaluationState.value = _evaluationState.value.let { s ->
            s.copy(selectedIds = if (productId in s.selectedIds) s.selectedIds - productId else s.selectedIds + productId)
        }
    }

    /** Atualiza o texto digitado de um critério de um produto. */
    fun onValueChange(productId: String, criterionId: String, text: String) {
        _evaluationState.value = _evaluationState.value.let { s ->
            val productInputs = (s.inputs[productId] ?: emptyMap()) + (criterionId to text)
            s.copy(inputs = s.inputs + (productId to productInputs))
        }
    }

    /** Limpa os estados da avaliação atual para iniciar uma nova do zero. */
    fun resetEvaluation() {
        _ahpState.value = AhpUiState()
        _evaluationState.value = EvaluationUiState()
        _results.value = emptyList()
        _isProcessing.value = false
        _errorMessage.value = null
    }

    /** Botão "Processar": roda AHP + TOPSIS e guarda o ranking em [results]. */
    fun process() {
        val ahp = _ahpState.value.result
        val evaluation = _evaluationState.value
        val category = evaluation.category

        if (category == null || ahp == null) {
            _errorMessage.value = "Dados da avaliação incompletos. Reinicie a avaliação."
            return
        }
        if (!ahp.isConsistent) {
            _errorMessage.value = "Razão de Consistência (RC) acima de 0,10. Revise as comparações AHP."
            return
        }
        if (!evaluation.canProceed) {
            _errorMessage.value = "Selecione ao menos 2 produtos e preencha todos os valores maiores que 0."
            return
        }

        _isProcessing.value = true
        _errorMessage.value = null
        try {
            val products = evaluation.selectedProducts
            val ahpScores = ahpEngine.calculateWeightedScores(products, category.criteria, ahp.weights)
            _results.value = topsisEngine.rank(products, category.criteria, ahp.weights, ahpScores)
        } catch (e: Exception) {
            _errorMessage.value = e.message ?: "Erro ao processar o ranking AHP-TOPSIS."
        } finally {
            _isProcessing.value = false
        }
    }

    private fun calculate(n: Int, positions: Map<Pair<Int, Int>, Int>): AhpResult {
        val comparisons = positions.map { (pair, pos) ->
            PairwiseComparison(pair.first, pair.second, AhpScale.positionToValue(pos))
        }
        val matrix = ahpEngine.buildMatrixFromComparisons(n, comparisons)
        return ahpEngine.calculateWeightsAndConsistency(matrix)
    }

    fun uploadCategoriesOnce(categories: List<CategoryData>, onComplete: (Result<Unit>) -> Unit = {}) {
        viewModelScope.launch {
            _isProcessing.value = true
            _errorMessage.value = null
            try {
                repository.syncCategoriesToFirestore(categories)
                onComplete(Result.success(Unit))
            } catch (e: Exception) {
                val msg = e.message ?: "Erro ao enviar categorias para o Firestore."
                _errorMessage.value = msg
                onComplete(Result.failure(e))
            } finally {
                _isProcessing.value = false
            }
        }
    }
}