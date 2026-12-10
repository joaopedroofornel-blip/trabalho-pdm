package com.pdm.sistemadeavaliacaodeprodutos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pdm.sistemadeavaliacaodeprodutos.ui.navigation.AppNavigation
import com.pdm.sistemadeavaliacaodeprodutos.ui.theme.SistemaDeAvaliacaoDeProdutosTheme
import com.pdm.sistemadeavaliacaodeprodutos.ui.viewmodel.DecisionViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SistemaDeAvaliacaoDeProdutosTheme {
                val viewModel: DecisionViewModel = viewModel()
                AppNavigation(categories = viewModel.categories)
            }
        }
    }
}