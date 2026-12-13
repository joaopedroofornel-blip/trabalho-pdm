package com.pdm.sistemadeavaliacaodeprodutos.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pdm.sistemadeavaliacaodeprodutos.data.model.CategoryData
import com.pdm.sistemadeavaliacaodeprodutos.data.model.Product
import com.pdm.sistemadeavaliacaodeprodutos.ui.screens.AhpMatrixScreen
import com.pdm.sistemadeavaliacaodeprodutos.ui.screens.CategoryDetailScreen
import com.pdm.sistemadeavaliacaodeprodutos.ui.screens.CategoryListScreen
import com.pdm.sistemadeavaliacaodeprodutos.ui.screens.ProductDetailScreen
import com.pdm.sistemadeavaliacaodeprodutos.ui.screens.ProductEvaluationScreen
import com.pdm.sistemadeavaliacaodeprodutos.ui.screens.SplashScreen
import com.pdm.sistemadeavaliacaodeprodutos.ui.screens.SummaryReviewScreen
import com.pdm.sistemadeavaliacaodeprodutos.ui.viewmodel.DecisionViewModel
import com.pdm.sistemadeavaliacaodeprodutos.ui.viewmodel.UiState
import com.pdm.sistemadeavaliacaodeprodutos.ui.screens.RankingScreen

@Composable
fun AppNavigation(viewModel: DecisionViewModel) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()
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
            when (val state = uiState) {
                is UiState.Success -> CategoryListScreen(
                    categories = state.categories,
                    onSelectCategory = { category ->
                        selectedCategory = category
                        navController.navigate("category_detail")
                    }
                )

                is UiState.Error -> ErrorContent(state.message, onRetry = viewModel::loadCategories)
                else -> LoadingContent()
            }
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
                        viewModel.startEvaluation(category)
                        navController.navigate("ahp_matrix")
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

        composable("ahp_matrix") {
            val ahpState by viewModel.ahpState.collectAsState()
            val category = ahpState.category
            if (category != null) {
                AhpMatrixScreen(
                    category = category,
                    state = ahpState,
                    onPositionChange = viewModel::onPositionChange,
                    onBack = { navController.popBackStack() },
                    onContinue = { navController.navigate("product_evaluation") }
                )
            }
        }

        composable("product_evaluation") {
            val evaluation by viewModel.evaluationState.collectAsState()
            val category = evaluation.category
            if (category != null) {
                ProductEvaluationScreen(
                    category = category,
                    state = evaluation,
                    onToggleProduct = viewModel::toggleProduct,
                    onValueChange = viewModel::onValueChange,
                    onBack = { navController.popBackStack() },
                    onContinue = { navController.navigate("summary_review") }
                )
            }
        }

        composable("summary_review") {
            val evaluation by viewModel.evaluationState.collectAsState()
            val ahpState by viewModel.ahpState.collectAsState()
            val category = evaluation.category
            val ahp = ahpState.result
            if (category != null && ahp != null) {
                SummaryReviewScreen(
                    category = category,
                    ahp = ahp,
                    products = evaluation.selectedProducts,
                    onBack = { navController.popBackStack() },
                    onProcess = {
                        viewModel.process()
                        navController.navigate("topsis_ranking")
                    }
                )
            }
        }

        composable("topsis_ranking") {
            val results by viewModel.results.collectAsState()
            val evaluation by viewModel.evaluationState.collectAsState()

            RankingScreen(
                results = results,
                onOpenProductDetail = { productId ->
                    val chosenResult = results.firstOrNull { it.product.id == productId }
                    if (chosenResult != null) {
                        if (selectedCategory == null) {
                            selectedCategory = evaluation.category
                        }
                        selectedProduct = chosenResult.product
                        navController.navigate("product_detail")
                    }
                },
                onNewEvaluation = {
                    viewModel.resetEvaluation()
                    selectedProduct = null
                    navController.navigate("category_list") {
                        popUpTo("category_list") { inclusive = false }
                    }
                }
            )
        }
    }
}


@Composable
private fun LoadingContent() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorContent(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(message, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
        Button(
            onClick = onRetry,
            modifier = Modifier.padding(top = 16.dp)
        ) { Text("Tentar novamente") }
    }
}