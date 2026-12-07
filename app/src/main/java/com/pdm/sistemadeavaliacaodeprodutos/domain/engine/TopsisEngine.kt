package com.pdm.sistemadeavaliacaodeprodutos.domain.engine

import com.pdm.sistemadeavaliacaodeprodutos.data.model.Criterion
import com.pdm.sistemadeavaliacaodeprodutos.data.model.CriterionType
import com.pdm.sistemadeavaliacaodeprodutos.data.model.DecisionResult
import com.pdm.sistemadeavaliacaodeprodutos.data.model.Product
import kotlin.math.pow
import kotlin.math.sqrt

class TopsisEngine {

    fun rank(
        products: List<Product>,
        criteria: List<Criterion>,
        weights: DoubleArray,
        ahpScores: Map<String, Double> = emptyMap()
    ): List<DecisionResult> {
        require(products.isNotEmpty()) { "A lista de produtos não pode estar vazia." }
        require(criteria.size == weights.size) { "Quantidade de critérios e pesos deve ser igual." }

        val m = products.size
        val n = criteria.size

        // 1. Matriz de decisão bruta (m x n)
        val raw = Array(m) { i ->
            DoubleArray(n) { j -> products[i].values[criteria[j].id] ?: 0.0 }
        }

        // 2. Normalização vetorial e matriz ponderada (v_ij = r_ij * w_j)
        val weighted = Array(m) { DoubleArray(n) }
        for (j in 0 until n) {
            val norm = sqrt((0 until m).sumOf { i -> raw[i][j].pow(2) })
            for (i in 0 until m) {
                val r = if (norm > 0.0) raw[i][j] / norm else 0.0
                weighted[i][j] = r * weights[j]
            }
        }

        // 3. Soluções Ideais Positiva (A+) e Negativa (A-)
        val idealPos = DoubleArray(n)
        val idealNeg = DoubleArray(n)
        for (j in 0 until n) {
            val col = (0 until m).map { i -> weighted[i][j] }
            if (criteria[j].type == CriterionType.BENEFICIO) {
                idealPos[j] = col.max()
                idealNeg[j] = col.min()
            } else {
                idealPos[j] = col.min()
                idealNeg[j] = col.max()
            }
        }

        // 4. Distâncias euclidianas (d+ e d-) e Coeficiente de Proximidade (CC_i)
        val results = products.mapIndexed { i, product ->
            val dPos = sqrt((0 until n).sumOf { j -> (weighted[i][j] - idealPos[j]).pow(2) })
            val dNeg = sqrt((0 until n).sumOf { j -> (weighted[i][j] - idealNeg[j]).pow(2) })
            val cc = if ((dPos + dNeg) > 0.0) dNeg / (dPos + dNeg) else 0.0

            DecisionResult(
                product = product,
                distanceToIdeal = dPos,
                distanceToAntiIdeal = dNeg,
                closenessCoefficient = cc,
                ahpScore = ahpScores[product.id] ?: 0.0,
                rankPosition = 0
            )
        }

        // 5. Ordenação decrescente por CC_i
        return results
            .sortedByDescending { it.closenessCoefficient }
            .mapIndexed { index, result -> result.copy(rankPosition = index + 1) }
    }
}