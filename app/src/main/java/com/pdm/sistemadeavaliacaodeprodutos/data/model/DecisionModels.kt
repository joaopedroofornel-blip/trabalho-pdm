package com.pdm.sistemadeavaliacaodeprodutos.data.model

enum class CriterionType {
    BENEFICIO,
    CUSTO
}

data class Criterion(
    val id: String,
    val name: String,
    val type: CriterionType,
    val unit: String = "",
    val description: String = ""
)

data class PairwiseComparison(
    val criterionAIndex: Int,
    val criterionBIndex: Int,
    val value: Double // Escala de Saaty: 1 a 9 (ou frações 1/9 a 1)
)

data class Product(
    val id: String,
    val name: String,
    val model: String = "",
    val manufacturer: String = "",
    val imageUrl: String = "",
    val description: String = "",
    val values: Map<String, Double> // Ex: "c1" -> 7200.0, "c2" -> 8500.0
)

data class AhpResult(
    val weights: DoubleArray,
    val lambdaMax: Double,
    val consistencyIndex: Double,    // IC
    val consistencyRatio: Double,    // RC
    val isConsistent: Boolean        // RC <= 0.10
)

data class DecisionResult(
    val product: Product,
    val distanceToIdeal: Double,     // d+
    val distanceToAntiIdeal: Double, // d-
    val closenessCoefficient: Double,// CC_i (TOPSIS)
    val ahpScore: Double = 0.0,      // Soma ponderada (AHP)
    val rankPosition: Int
)