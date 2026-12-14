package com.pdm.sistemadeavaliacaodeprodutos

import com.pdm.sistemadeavaliacaodeprodutos.data.model.Criterion
import com.pdm.sistemadeavaliacaodeprodutos.data.model.CriterionType
import com.pdm.sistemadeavaliacaodeprodutos.data.model.Product
import com.pdm.sistemadeavaliacaodeprodutos.domain.engine.TopsisEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TopsisEngineTest {

    private val topsisEngine = TopsisEngine()

    @Test
    fun `deve ordenar produtos respeitando criterios de beneficio e custo e CC_i entre 0 e 1`() {
        val criteria = listOf(
            Criterion(id = "c1", name = "Desempenho", type = CriterionType.BENEFICIO, unit = "pts"),
            Criterion(id = "c2", name = "Preço", type = CriterionType.CUSTO, unit = "R$")
        )
        val weights = doubleArrayOf(0.6, 0.4)

        val best = Product(
            id = "p_best",
            name = "Produto Melhor",
            model = "M1",
            manufacturer = "Marca",
            imageUrl = "",
            description = "",
            values = mapOf("c1" to 100.0, "c2" to 2000.0)
        )
        val worst = Product(
            id = "p_worst",
            name = "Produto Pior",
            model = "M2",
            manufacturer = "Marca",
            imageUrl = "",
            description = "",
            values = mapOf("c1" to 40.0, "c2" to 9000.0)
        )

        val ranking = topsisEngine.rank(
            products = listOf(worst, best),
            criteria = criteria,
            weights = weights
        )

        assertEquals(2, ranking.size)
        assertEquals("p_best", ranking.first().product.id)
        ranking.forEach { item ->
            assertTrue(item.closenessCoefficient in 0.0..1.0)
            assertTrue(item.distanceToIdeal >= 0.0)
            assertTrue(item.distanceToAntiIdeal >= 0.0)
        }
    }
}
