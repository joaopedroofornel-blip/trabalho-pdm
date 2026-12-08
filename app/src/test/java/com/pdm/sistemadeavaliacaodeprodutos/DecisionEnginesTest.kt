package com.pdm.sistemadeavaliacaodeprodutos

import com.pdm.sistemadeavaliacaodeprodutos.data.model.Criterion
import com.pdm.sistemadeavaliacaodeprodutos.data.model.CriterionType
import com.pdm.sistemadeavaliacaodeprodutos.data.model.PairwiseComparison
import com.pdm.sistemadeavaliacaodeprodutos.data.model.Product
import com.pdm.sistemadeavaliacaodeprodutos.domain.engine.AhpEngine
import com.pdm.sistemadeavaliacaodeprodutos.domain.engine.TopsisEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DecisionEnginesTest {

    private val ahpEngine = AhpEngine()
    private val topsisEngine = TopsisEngine()

    @Test
    fun `testa consistencia AHP e ranking TOPSIS com 5 criterios e 4 produtos`() {
        val criteria = listOf(
            Criterion("c1", "Desempenho", CriterionType.BENEFICIO),
            Criterion("c2", "Preço", CriterionType.CUSTO),
            Criterion("c3", "Bateria", CriterionType.BENEFICIO),
            Criterion("c4", "Peso", CriterionType.CUSTO),
            Criterion("c5", "Construção", CriterionType.BENEFICIO)
        )

        val matrix = arrayOf(
            doubleArrayOf(1.0, 2.0, 3.0, 5.0, 3.0),
            doubleArrayOf(0.5, 1.0, 2.0, 4.0, 2.0),
            doubleArrayOf(1.0 / 3.0, 0.5, 1.0, 2.0, 1.0),
            doubleArrayOf(0.2, 0.25, 0.5, 1.0, 0.5),
            doubleArrayOf(1.0 / 3.0, 0.5, 1.0, 2.0, 1.0)
        )

        val ahp = ahpEngine.calculateWeightsAndConsistency(matrix)
        assertTrue("RC deveria ser <= 0.10, foi ${ahp.consistencyRatio}", ahp.isConsistent)
        assertEquals(1.0, ahp.weights.sum(), 0.0001)

        val products = listOf(
            Product("p1", "Notebook A", values = mapOf("c1" to 9500.0, "c2" to 12000.0, "c3" to 8.0, "c4" to 2.2, "c5" to 9.0)),
            Product("p2", "Notebook B", values = mapOf("c1" to 6800.0, "c2" to 9500.0, "c3" to 14.0, "c4" to 1.2, "c5" to 9.0)),
            Product("p3", "Notebook C", values = mapOf("c1" to 7200.0, "c2" to 5200.0, "c3" to 9.0, "c4" to 1.7, "c5" to 7.0)),
            Product("p4", "Notebook D", values = mapOf("c1" to 8100.0, "c2" to 8000.0, "c3" to 10.0, "c4" to 1.9, "c5" to 8.5))
        )

        val ahpScores = ahpEngine.calculateWeightedScores(products, criteria, ahp.weights)
        val ranking = topsisEngine.rank(products, criteria, ahp.weights, ahpScores)

        assertEquals(4, ranking.size)
        assertEquals(1, ranking.first().rankPosition)
    }

    @Test
    fun `valida cenario de Smartphones com pares de comparacao e Smartphone C em primeiro`() {
        val criteria = listOf(
            Criterion("c1", "Desempenho", CriterionType.BENEFICIO, "pontos"),
            Criterion("c2", "Preço de venda", CriterionType.CUSTO, "R$"),
            Criterion("c3", "Qualidade de câmeras", CriterionType.BENEFICIO, "nota"),
            Criterion("c4", "Autonomia de bateria", CriterionType.BENEFICIO, "mAh"),
            Criterion("c5", "Armazenamento interno", CriterionType.BENEFICIO, "GB")
        )

        val comparisons = listOf(
            PairwiseComparison(0, 1, 1.0),
            PairwiseComparison(0, 2, 2.0),
            PairwiseComparison(0, 3, 2.0),
            PairwiseComparison(0, 4, 3.0),
            PairwiseComparison(1, 2, 2.0),
            PairwiseComparison(1, 3, 2.0),
            PairwiseComparison(1, 4, 3.0),
            PairwiseComparison(2, 3, 1.0),
            PairwiseComparison(2, 4, 2.0),
            PairwiseComparison(3, 4, 2.0)
        )

        val matrix = ahpEngine.buildMatrixFromComparisons(criteria.size, comparisons)
        val ahp = ahpEngine.calculateWeightsAndConsistency(matrix)

        assertTrue(ahp.isConsistent)
        assertEquals(0.0030, ahp.consistencyRatio, 0.001)

        val products = listOf(
            Product("p1", "Smartphone A", values = mapOf("c1" to 7200.0, "c2" to 8500.0, "c3" to 9.0, "c4" to 4500.0, "c5" to 512.0)),
            Product("p2", "Smartphone B", values = mapOf("c1" to 6000.0, "c2" to 7000.0, "c3" to 10.0, "c4" to 4800.0, "c5" to 256.0)),
            Product("p3", "Smartphone C", values = mapOf("c1" to 4200.0, "c2" to 2500.0, "c3" to 7.0, "c4" to 5000.0, "c5" to 128.0)),
            Product("p4", "Smartphone D", values = mapOf("c1" to 3500.0, "c2" to 1800.0, "c3" to 6.0, "c4" to 6500.0, "c5" to 128.0))
        )

        val ranking = topsisEngine.rank(products, criteria, ahp.weights)
        assertEquals("Smartphone C", ranking.first().product.name)
        assertEquals(0.5934, ranking.first().closenessCoefficient, 0.001)
    }

    @Test
    fun `bloqueia matriz AHP inconsistente quando RC maior que 0,10`() {
        val inconsistentMatrix = arrayOf(
            doubleArrayOf(1.0, 9.0, 1.0 / 9.0, 1.0, 1.0),
            doubleArrayOf(1.0 / 9.0, 1.0, 9.0, 1.0, 1.0),
            doubleArrayOf(9.0, 1.0 / 9.0, 1.0, 1.0, 1.0),
            doubleArrayOf(1.0, 1.0, 1.0, 1.0, 1.0),
            doubleArrayOf(1.0, 1.0, 1.0, 1.0, 1.0)
        )
        val ahp = ahpEngine.calculateWeightsAndConsistency(inconsistentMatrix)
        assertFalse(ahp.isConsistent)
        assertTrue(ahp.consistencyRatio > 0.10)
    }
}