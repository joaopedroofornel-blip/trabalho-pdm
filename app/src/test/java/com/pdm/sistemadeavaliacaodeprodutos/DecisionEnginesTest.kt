package com.pdm.sistemadeavaliacaodeprodutos

import com.pdm.sistemadeavaliacaodeprodutos.data.model.Criterion
import com.pdm.sistemadeavaliacaodeprodutos.data.model.CriterionType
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

        // Matriz 5x5 consistente (exemplo de Notebooks)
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