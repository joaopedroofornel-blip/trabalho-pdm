package com.pdm.sistemadeavaliacaodeprodutos.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pdm.sistemadeavaliacaodeprodutos.data.model.AhpResult
import com.pdm.sistemadeavaliacaodeprodutos.data.model.CategoryData
import com.pdm.sistemadeavaliacaodeprodutos.data.model.PairwiseComparison
import com.pdm.sistemadeavaliacaodeprodutos.data.repository.DecisionRepository
import com.pdm.sistemadeavaliacaodeprodutos.domain.engine.AhpEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Estado do carregamento das categorias (Idle, Loading, Success, Error), como no relatório da Fase 1. */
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

class DecisionViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DecisionRepository(application)
    private val ahpEngine = AhpEngine()

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _ahpState = MutableStateFlow(AhpUiState())
    val ahpState: StateFlow<AhpUiState> = _ahpState.asStateFlow()

    init {
        loadCategories()
    }

    fun loadCategories() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            repository.getCategories().fold(
                onSuccess = { list ->
                    _uiState.value =
                        if (list.isEmpty()) UiState.Error("Nenhuma categoria encontrada.")
                        else UiState.Success(list)
                },
                onFailure = { _uiState.value = UiState.Error(it.message ?: "Erro ao carregar os dados.") }
            )
        }
    }

    /** Chamado ao tocar em "Iniciar Avaliação": sliders começam nos valores padrão da categoria. */
    fun startEvaluation(category: CategoryData) {
        val n = category.criteria.size
        val pairs = buildList {
            for (i in 0 until n) for (j in i + 1 until n) add(i to j)
        }
        val defaults = mutableMapOf<Pair<Int, Int>, Int>()
        category.pairwiseComparisons.forEach { c ->
            val a = c.criterionAIndex
            val b = c.criterionBIndex
            if (a == b || a !in 0 until n || b !in 0 until n) return@forEach
            if (a < b) defaults[a to b] = `AhpScale.kt`.valueToPosition(c.value)
            else defaults[b to a] = `AhpScale.kt`.valueToPosition(1.0 / c.value)
        }
        val positions = pairs.associateWith { defaults[it] ?: 0 }
        _ahpState.value = AhpUiState(
            category = category,
            pairs = pairs,
            positions = positions,
            result = calculate(n, positions)
        )
    }

    /** Chamado a cada movimento de slider: atualiza a posição e recalcula pesos e RC na hora. */
    fun onPositionChange(pair: Pair<Int, Int>, position: Int) {
        val current = _ahpState.value
        val category = current.category ?: return
        val positions = current.positions + (pair to position.coerceIn(`AhpScale.kt`.MIN_POSITION, `AhpScale.kt`.MAX_POSITION))
        _ahpState.value = current.copy(
            positions = positions,
            result = calculate(category.criteria.size, positions)
        )
    }

    private fun calculate(n: Int, positions: Map<Pair<Int, Int>, Int>): AhpResult {
        val comparisons = positions.map { (pair, pos) ->
            PairwiseComparison(pair.first, pair.second, `AhpScale.kt`.positionToValue(pos))
        }
        val matrix = ahpEngine.buildMatrixFromComparisons(n, comparisons)
        return ahpEngine.calculateWeightsAndConsistency(matrix)
    }
}
