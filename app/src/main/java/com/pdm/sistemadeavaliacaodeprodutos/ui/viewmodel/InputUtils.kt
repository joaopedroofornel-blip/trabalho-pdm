package com.pdm.sistemadeavaliacaodeprodutos.ui.viewmodel

import kotlin.math.abs
import kotlin.math.floor

/** Converte o texto digitado em número. Aceita vírgula ou ponto; devolve null se inválido. */
fun parseDecimal(text: String): Double? =
    text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() }

/** 9500.0 -> "9500" | 2.2 -> "2.2" (para preencher os campos de texto). */
fun formatNumber(value: Double): String =
    if (value == floor(value) && abs(value) < 1e15) value.toLong().toString() else value.toString() < 1e15) value.toLong().toString() else value.toString()