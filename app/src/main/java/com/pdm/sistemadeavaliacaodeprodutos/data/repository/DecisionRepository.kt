package com.pdm.sistemadeavaliacaodeprodutos.data.repository

import android.content.Context
import com.google.firebase.firestore.FirebaseFirestore
import com.pdm.sistemadeavaliacaodeprodutos.data.model.CategoryData
import com.pdm.sistemadeavaliacaodeprodutos.data.model.Criterion
import com.pdm.sistemadeavaliacaodeprodutos.data.model.CriterionType
import com.pdm.sistemadeavaliacaodeprodutos.data.model.PairwiseComparison
import com.pdm.sistemadeavaliacaodeprodutos.data.model.Product
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject


class DecisionRepository(
    private val context: Context,
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val seedAssetFileName: String = "categories_seed.json"
) {

    suspend fun getCategories(): Result<List<CategoryData>> {
        return try {
            val snapshot = firestore.collection("categories").get().await()
            val remoteCategories = snapshot.documents.mapNotNull { doc ->
                parseCategoryFromMap(doc.id, doc.data ?: emptyMap())
            }
            if (remoteCategories.isNotEmpty()) {
                Result.success(remoteCategories)
            } else {
                Result.success(loadCategoriesFromAssets())
            }
        } catch (_: Exception) {
            runCatching { loadCategoriesFromAssets() }
        }
    }

    fun loadCategoriesFromAssets(): List<CategoryData> {
        val jsonText = context.assets.open(seedAssetFileName).bufferedReader().use { it.readText() }
        val root = JSONObject(jsonText)
        val categoriesArray = root.optJSONArray("categories") ?: JSONArray()

        return List(categoriesArray.length()) { index ->
            val catObj = categoriesArray.getJSONObject(index)
            val criteriaList = parseCriteriaJson(catObj.optJSONArray("criteria"))
            val comparisonsList = parseComparisonsJson(catObj.optJSONArray("pairwiseComparisons"))
            val productsList = parseProductsJson(catObj.optJSONArray("products"))

            CategoryData(
                id = catObj.optString("id"),
                name = catObj.optString("name"),
                description = catObj.optString("description"),
                criteria = criteriaList,
                pairwiseComparisons = comparisonsList,
                products = productsList
            )
        }
    }

    private fun parseCategoryFromMap(docId: String, data: Map<String, Any>): CategoryData? {
        val name = data["name"] as? String ?: return null
        val description = data["description"] as? String ?: ""

        val rawCriteria = data["criteria"] as? List<*> ?: emptyList<Any>()
        val criteria = rawCriteria.mapNotNull { item ->
            val map = item as? Map<*, *> ?: return@mapNotNull null
            val typeStr = (map["type"] as? String)?.uppercase() ?: "BENEFICIO"
            val type = runCatching { CriterionType.valueOf(typeStr) }.getOrDefault(CriterionType.BENEFICIO)
            Criterion(
                id = map["id"] as? String ?: "",
                name = map["name"] as? String ?: "",
                type = type,
                unit = map["unit"] as? String ?: "",
                description = map["description"] as? String ?: ""
            )
        }

        val rawComparisons = data["pairwiseComparisons"] as? List<*> ?: emptyList<Any>()
        val comparisons = rawComparisons.mapNotNull { item ->
            val map = item as? Map<*, *> ?: return@mapNotNull null
            PairwiseComparison(
                criterionAIndex = (map["criterionAIndex"] as? Number)?.toInt() ?: 0,
                criterionBIndex = (map["criterionBIndex"] as? Number)?.toInt() ?: 0,
                value = (map["value"] as? Number)?.toDouble() ?: 1.0
            )
        }

        val rawProducts = data["products"] as? List<*> ?: emptyList<Any>()
        val products = rawProducts.mapNotNull { item ->
            val map = item as? Map<*, *> ?: return@mapNotNull null
            val rawValues = map["values"] as? Map<*, *> ?: emptyMap<Any, Any>()
            val parsedValues = rawValues.entries.mapNotNull { (k, v) ->
                val key = k as? String ?: return@mapNotNull null
                val num = (v as? Number)?.toDouble() ?: return@mapNotNull null
                key to num
            }.toMap()

            Product(
                id = map["id"] as? String ?: "",
                name = map["name"] as? String ?: "",
                model = map["model"] as? String ?: "",
                manufacturer = map["manufacturer"] as? String ?: "",
                imageUrl = map["imageUrl"] as? String ?: "",
                description = map["description"] as? String ?: "",
                values = parsedValues
            )
        }

        return CategoryData(
            id = (data["id"] as? String)?.ifBlank { docId } ?: docId,
            name = name,
            description = description,
            criteria = criteria,
            pairwiseComparisons = comparisons,
            products = products
        )
    }

    private fun parseCriteriaJson(array: JSONArray?): List<Criterion> {
        if (array == null) return emptyList()
        return List(array.length()) { i ->
            val obj = array.getJSONObject(i)
            val typeStr = obj.optString("type", "BENEFICIO").uppercase()
            val type = runCatching { CriterionType.valueOf(typeStr) }.getOrDefault(CriterionType.BENEFICIO)
            Criterion(
                id = obj.optString("id"),
                name = obj.optString("name"),
                type = type,
                unit = obj.optString("unit"),
                description = obj.optString("description")
            )
        }
    }

    private fun parseComparisonsJson(array: JSONArray?): List<PairwiseComparison> {
        if (array == null) return emptyList()
        return List(array.length()) { i ->
            val obj = array.getJSONObject(i)
            PairwiseComparison(
                criterionAIndex = obj.optInt("criterionAIndex"),
                criterionBIndex = obj.optInt("criterionBIndex"),
                value = obj.optDouble("value", 1.0)
            )
        }
    }

    private fun parseProductsJson(array: JSONArray?): List<Product> {
        if (array == null) return emptyList()
        return List(array.length()) { i ->
            val obj = array.getJSONObject(i)
            val valuesObj = obj.optJSONObject("values") ?: JSONObject()
            val valuesMap = mutableMapOf<String, Double>()
            val keys = valuesObj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                valuesMap[key] = valuesObj.optDouble(key, 0.0)
            }

            Product(
                id = obj.optString("id"),
                name = obj.optString("name"),
                model = obj.optString("model"),
                manufacturer = obj.optString("manufacturer"),
                imageUrl = obj.optString("imageUrl"),
                description = obj.optString("description"),
                values = valuesMap
            )
        }
    }

    suspend fun syncCategoriesToFirestore(categories: List<CategoryData>) {
        categories.forEach { category ->
            val docId = category.id.ifBlank { category.name.lowercase().replace(" ", "_") }
            val payload = mapOf(
                "id" to docId,
                "name" to category.name,
                "description" to category.description,
                "criteria" to category.criteria.map { criterion ->
                    mapOf(
                        "id" to criterion.id,
                        "name" to criterion.name,
                        "type" to criterion.type.name,
                        "unit" to criterion.unit,
                        "description" to criterion.description
                    )
                },
                "pairwiseComparisons" to category.pairwiseComparisons.map { comp ->
                    mapOf(
                        "criterionAIndex" to comp.criterionAIndex,
                        "criterionBIndex" to comp.criterionBIndex,
                        "value" to comp.value
                    )
                },
                "products" to category.products.map { product ->
                    mapOf(
                        "id" to product.id,
                        "name" to product.name,
                        "model" to product.model,
                        "manufacturer" to product.manufacturer,
                        "imageUrl" to product.imageUrl,
                        "description" to product.description,
                        "values" to product.values
                    )
                }
            )

            firestore.collection("categories")
                .document(docId)
                .set(payload)
                .await()
        }
    }
}