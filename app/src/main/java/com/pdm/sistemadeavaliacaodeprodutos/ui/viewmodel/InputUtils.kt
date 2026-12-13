package com.pdm.sistemadeavaliacaodeprodutos.ui.viewmodel

/** Converte o texto digitado em número. Aceita vírgula ou ponto; devolve null se inválido. */
fun parseDecimal(text: String): Double? =
    text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() }

/** 9500.0 -> "9500" | 2.2 -> "2.2" (para preencher os campos de texto). */
fun formatNumber(value: Double): String {
    val inteiro = value.toLong()
    return if (inteiro.toDouble() == value) inteiro.toString() else value.toString()
}