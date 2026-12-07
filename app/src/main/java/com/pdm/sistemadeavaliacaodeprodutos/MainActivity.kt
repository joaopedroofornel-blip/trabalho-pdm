package com.pdm.sistemadeavaliacaodeprodutos

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.lifecycleScope
import com.pdm.sistemadeavaliacaodeprodutos.data.repository.DecisionRepository
import com.pdm.sistemadeavaliacaodeprodutos.ui.theme.SistemaDeAvaliaçãoDeProdutosTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SistemaDeAvaliaçãoDeProdutosTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }

        // Chamada temporária para subir as categorias para o Firestore uma vez
        lifecycleScope.launch {
            val repo = DecisionRepository(applicationContext)
            val result = repo.seedCategoriesIfEmpty()
            Log.d("FIREBASE_SEED", "Resultado do seed: $result")
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    SistemaDeAvaliaçãoDeProdutosTheme {
        Greeting("Android")
    }
}