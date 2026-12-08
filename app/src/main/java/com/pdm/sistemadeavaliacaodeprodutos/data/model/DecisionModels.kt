
package com.pdm.sistemadeavaliacaodeprodutos.data.model

enum class CriterionType {
    BENEFICIO,
    CUSTO
}

data class Criterion(
    val id: String = "",
    val name: String = "",
    val type: CriterionType = CriterionType.BENEFICIO,
    val unit: String = "",
    val description: String = ""
)

data class PairwiseComparison(
    val criterionAIndex: Int = 0,
    val criterionBIndex: Int = 0,
    val value: Double = 1.0
)

data class Product(
    val id: String = "",
    val name: String = "",
    val model: String = "",
    val manufacturer: String = "",
    val imageUrl: String = "",
    val description: String = "",
    val values: Map<String, Double> = emptyMap()
)

data class CategoryData(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val criteria: List<Criterion> = emptyList(),
    val pairwiseComparisons: List<PairwiseComparison> = emptyList(),
    val products: List<Product> = emptyList()
)

data class AhpResult(
    val weights: DoubleArray,
    val lambdaMax: Double,
    val consistencyIndex: Double,
    val consistencyRatio: Double,
    val isConsistent: Boolean
)

data class DecisionResult(
    val product: Product,
    val distanceToIdeal: Double,
    val distanceToAntiIdeal: Double,
    val closenessCoefficient: Double,
    val ahpScore: Double = 0.0,
    val rankPosition: Int
)
