package com.pdm.sistemadeavaliacaodeprodutos

import com.pdm.sistemadeavaliacaodeprodutos.ui.viewmodel.EvaluationUiState
import com.pdm.sistemadeavaliacaodeprodutos.ui.viewmodel.formatNumber
import com.pdm.sistemadeavaliacaodeprodutos.ui.viewmodel.parseDecimal
import com.pdm.sistemadeavaliacaodeprodutos.data.model.CategoryData
import com.pdm.sistemadeavaliacaodeprodutos.data.model.Criterion
import com.pdm.sistemadeavaliacaodeprodutos.data.model.Product
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InputUtilsTest {

    @Test
    fun parseAceitaPontoEVirgula() {
        assertEquals(2.2, parseDecimal("2.2")!!, 1e-9)
        assertEquals(2.2, parseDecimal("2,2")!!, 1e-9)
        assertEquals(9500.0, parseDecimal(" 9500 ")!!, 1e-9)
    }

    @Test
    fun parseRejeitaTextoInvalido() {
        assertNull(parseDecimal(""))
        assertNull(parseDecimal("abc"))
        assertNull(parseDecimal("1,2,3"))
        assertNull(parseDecimal("NaN"))
    }

    @Test
    fun formatNumberTiraZeroDesnecessario() {
        assertEquals("9500", formatNumber(9500.0))
        assertEquals("2.2", formatNumber(2.2))
    }

    private val category = CategoryData(
        id = "cat",
        name = "Categoria",
        criteria = listOf(Criterion("c1", "A"), Criterion("c2", "B")),
        products = listOf(
            Product("p1", "P1", values = mapOf("c1" to 1.0, "c2" to 2.0)),
            Product("p2", "P2", values = mapOf("c1" to 3.0, "c2" to 4.0)),
            Product("p3", "P3", values = mapOf("c1" to 5.0, "c2" to 6.0))
        )
    )

    private fun state(selected: Set<String>, c1p2: String = "3") = EvaluationUiState(
        category = category,
        selectedIds = selected,
        inputs = mapOf(
            "p1" to mapOf("c1" to "1", "c2" to "2"),
            "p2" to mapOf("c1" to c1p2, "c2" to "4"),
            "p3" to mapOf("c1" to "5", "c2" to "6")
        )
    )

    @Test
    fun exigeAoMenosDoisProdutos() {
        assertFalse(state(setOf("p1")).canProceed)
        assertTrue(state(setOf("p1", "p2")).canProceed)
    }

    @Test
    fun campoInvalidoBloqueiaAvanco() {
        assertFalse(state(setOf("p1", "p2"), c1p2 = "abc").canProceed)
        assertFalse(state(setOf("p1", "p2"), c1p2 = "0").canProceed)
    }

    @Test
    fun campoInvalidoDeProdutoNaoSelecionadoNaoBloqueia() {
        assertTrue(state(setOf("p1", "p3")).copy(
            inputs = state(setOf()).inputs + ("p2" to mapOf("c1" to "x", "c2" to "y"))
        ).canProceed)
    }

    @Test
    fun produtosSelecionadosUsamValoresDigitados() {
        val s = state(setOf("p1", "p2"), c1p2 = "7,5")
        val p2 = s.selectedProducts.first { it.id == "p2" }
        assertEquals(7.5, p2.values["c1"]!!, 1e-9)
        assertEquals(2, s.selectedProducts.size)
    }
}