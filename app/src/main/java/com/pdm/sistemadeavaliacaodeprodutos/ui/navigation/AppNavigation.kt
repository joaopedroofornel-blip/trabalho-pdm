package com.pdm.sistemadeavaliacaodeprodutos.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pdm.sistemadeavaliacaodeprodutos.data.model.CategoryData
import com.pdm.sistemadeavaliacaodeprodutos.data.model.Product
import com.pdm.sistemadeavaliacaodeprodutos.ui.screens.CategoryDetailScreen
import com.pdm.sistemadeavaliacaodeprodutos.ui.screens.CategoryListScreen
import com.pdm.sistemadeavaliacaodeprodutos.ui.screens.ProductDetailScreen
import com.pdm.sistemadeavaliacaodeprodutos.ui.screens.SplashScreen

@Composable
fun AppNavigation(
    categories: List<CategoryData>
) {
    val navController = rememberNavController()
    var selectedCategory by remember { mutableStateOf<CategoryData?>(null) }
    var selectedProduct by remember { mutableStateOf<Product?>(null) }

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {
        composable("splash") {
            SplashScreen(
                onTimeout = {
                    navController.navigate("category_list") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            )
        }

        composable("category_list") {
            CategoryListScreen(
                categories = categories,
                onSelectCategory = { category ->
                    selectedCategory = category
                    navController.navigate("category_detail")
                }
            )
        }

        composable("category_detail") {
            selectedCategory?.let { category ->
                CategoryDetailScreen(
                    category = category,
                    onBack = { navController.popBackStack() },
                    onProductClick = { product ->
                        selectedProduct = product
                        navController.navigate("product_detail")
                    },
                    onStartEvaluation = {
                    }
                )
            }
        }

        composable("product_detail") {
            val category = selectedCategory
            val product = selectedProduct
            if (category != null && product != null) {
                ProductDetailScreen(
                    product = product,
                    criteria = category.criteria,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}