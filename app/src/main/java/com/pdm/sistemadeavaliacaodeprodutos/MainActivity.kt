package com.pdm.sistemadeavaliacaodeprodutos

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pdm.sistemadeavaliacaodeprodutos.ui.navigation.AppNavigation
import com.pdm.sistemadeavaliacaodeprodutos.ui.theme.SistemaDeAvaliacaoDeProdutosTheme
import com.pdm.sistemadeavaliacaodeprodutos.ui.viewmodel.DecisionViewModel
import com.pdm.sistemadeavaliacaodeprodutos.ui.viewmodel.UiState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SistemaDeAvaliacaoDeProdutosTheme {
                val viewModel: DecisionViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsState()
                var hasSyncedImages by rememberSaveable { mutableStateOf(false) }

                LaunchedEffect(uiState, hasSyncedImages) {
                    val current = uiState
                    if (!hasSyncedImages && current is UiState.Success) {
                        hasSyncedImages = true
                        val updatedCategories = current.categories.map { category ->
                            category.copy(
                                products = category.products.map { product ->
                                    product.copy(
                                        imageUrl = product.imageUrl.ifBlank {
                                            "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?auto=format&fit=crop&w=800&q=80"
                                        }
                                    )
                                }
                            )
                        }
                        viewModel.uploadCategoriesOnce(updatedCategories) { result ->
                            result.onSuccess {
                                Log.d("FirestoreSync", "Categorias atualizadas com sucesso.")
                                viewModel.loadCategories()
                            }.onFailure { err ->
                                Log.e("FirestoreSync", "Falha ao atualizar Firestore", err)
                            }
                        }
                    }
                }

                AppNavigation(viewModel = viewModel)
            }
        }
    }
}