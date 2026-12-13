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
            }
        }
    }
}