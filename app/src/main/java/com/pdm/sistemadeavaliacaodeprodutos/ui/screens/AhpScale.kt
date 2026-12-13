package com.pdm.sistemadeavaliacaodeprodutos.domain.engine

import kotlin.math.roundToInt

/**
 * Conversão entre a posição do slider (-8..8) e a escala de Saaty (1 a 9).
 *  posição 0  -> 1 (igual importância)
 *  posição +k -> critério da ESQUERDA é (k+1) vezes mais importante  -> valor k+1
 *  posição -k -> critério da DIREITA é (k+1) vezes mais importante   -> valor 1/(k+1)
 * O valor devolvido já é o a_ij da matriz (a_ji recebe o inverso no AhpEngine).
 */
object AhpScale {
    const val MIN_POSITION = -8
    const val MAX_POSITION = 8

    fun positionToValue(position: Int): Double {
        val p = position.coerceIn(MIN_POSITION, MAX_POSITION)
        return if (p >= 0) (p + 1).toDouble() else 1.0 / (-p + 1)
    }

    /** Inverso de [positionToValue]; valores fora de 1/9..9 são limitados. */
    fun valueToPosition(value: Double): Int {
        if (value <= 0.0) return 0
        val p = if (value >= 1.0) value.roundToInt() - 1 else -((1.0 / value).roundToInt() - 1)
        return p.coerceIn(MIN_POSITION, MAX_POSITION)
    }

    /** Texto da escala de Saaty para um valor de 1 a 9. */
    fun describe(value: Int): String = when (value) {
        1 -> "igual"
        2 -> "intermediária"
        3 -> "moderada"
        4 -> "intermediária"
        5 -> "forte"
        6 -> "intermediária"
        7 -> "muito forte"
        8 -> "intermediária"
        else -> "extrema"
    }
}
