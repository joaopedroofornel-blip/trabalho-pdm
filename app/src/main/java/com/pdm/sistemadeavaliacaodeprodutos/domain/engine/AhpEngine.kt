package com.pdm.sistemadeavaliacaodeprodutos.domain.engine

import com.pdm.sistemadeavaliacaodeprodutos.data.model.AhpResult
import com.pdm.sistemadeavaliacaodeprodutos.data.model.Criterion
import com.pdm.sistemadeavaliacaodeprodutos.data.model.CriterionType
import com.pdm.sistemadeavaliacaodeprodutos.data.model.PairwiseComparison
import com.pdm.sistemadeavaliacaodeprodutos.data.model.Product

class AhpEngine {

    companion object {
        // Índice Aleatório (IR) de Saaty para matrizes de ordem 1 a 10 (n=5 -> 1.12)
        private val RI_TABLE = mapOf(
            1 to 0.00, 2 to 0.00, 3 to 0.58, 4 to 0.90, 5 to 1.12,
            6 to 1.24, 7 to 1.32, 8 to 1.41, 9 to 1.45, 10 to 1.49
        )
        const val CONSISTENCY_LIMIT = 0.10
    }

    fun buildMatrixFromComparisons(
        criteriaCount: Int,
        comparisons: List<PairwiseComparison>
    ): Array<DoubleArray> {
        require(criteriaCount > 0) { "O número de critérios deve ser maior que zero." }

        val matrix = Array(criteriaCount) { i ->
            DoubleArray(criteriaCount) { j -> if (i == j) 1.0 else 1.0 }
        }

        for (comp in comparisons) {
            val i = comp.criterionAIndex
            val j = comp.criterionBIndex
            if (i in 0 until criteriaCount && j in 0 until criteriaCount && i != j && comp.value > 0.0) {
                matrix[i][j] = comp.value
                matrix[j][i] = 1.0 / comp.value
            }
        }
        return matrix
    }

    fun calculateWeightsAndConsistency(matrix: Array<DoubleArray>): AhpResult {
        val n = matrix.size
        require(n > 0 && matrix.all { it.size == n }) { "Matriz AHP deve ser quadrada." }

        // 1. Soma das colunas
        val colSums = DoubleArray(n)
        for (j in 0 until n) {
            var sum = 0.0
            for (i in 0 until n) sum += matrix[i][j]
            colSums[j] = sum
        }

        // 2. Normalização e média das linhas (vetor de pesos w)
        val weights = DoubleArray(n)
        for (i in 0 until n) {
            var rowSum = 0.0
            for (j in 0 until n) {
                rowSum += matrix[i][j] / colSums[j]
            }
            weights[i] = rowSum / n
        }

        // 3. Autovalor máximo (lambdaMax)
        var lambdaSum = 0.0
        for (i in 0 until n) {
            var aw = 0.0
            for (j in 0 until n) {
                aw += matrix[i][j] * weights[j]
            }
            lambdaSum += aw / weights[i]
        }
        val lambdaMax = lambdaSum / n

        // 4. IC e RC
        val ic = if (n > 1) (lambdaMax - n) / (n - 1) else 0.0
        val ir = RI_TABLE[n] ?: 1.12
        val rc = if (ir > 0.0) ic / ir else 0.0

        return AhpResult(
            weights = weights,
            lambdaMax = lambdaMax,
            consistencyIndex = ic,
            consistencyRatio = rc,
            isConsistent = rc <= CONSISTENCY_LIMIT
        )
    }

    // Ranking AHP por soma ponderada das alternativas normalizadas
    fun calculateWeightedScores(
        products: List<Product>,
        criteria: List<Criterion>,
        weights: DoubleArray
    ): Map<String, Double> {
        if (products.isEmpty() || criteria.isEmpty()) return emptyMap()

        val scores = DoubleArray(products.size)

        criteria.forEachIndexed { j, criterion ->
            val rawValues = products.map { product ->
                val v = product.values[criterion.id] ?: 0.0
                if (criterion.type == CriterionType.CUSTO) {
                    if (v > 0.0) 1.0 / v else 0.0
                } else {
                    v
                }
            }
            val colSum = rawValues.sum()
            if (colSum > 0.0) {
                products.indices.forEach { i ->
                    scores[i] += (rawValues[i] / colSum) * weights[j]
                }
            }
        }

        return products.mapIndexed { i, product -> product.id to scores[i] }.toMap()
    }
}