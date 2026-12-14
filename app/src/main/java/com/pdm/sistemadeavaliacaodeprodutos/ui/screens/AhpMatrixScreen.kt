package com.pdm.sistemadeavaliacaodeprodutos.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pdm.sistemadeavaliacaodeprodutos.data.model.AhpResult
import com.pdm.sistemadeavaliacaodeprodutos.data.model.CategoryData
import com.pdm.sistemadeavaliacaodeprodutos.domain.engine.AhpScale
import com.pdm.sistemadeavaliacaodeprodutos.ui.viewmodel.AhpUiState
import kotlin.math.roundToInt

private val ConsistentGreen = Color(0xFF2E7D32)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AhpMatrixScreen(
    category: CategoryData,
    state: AhpUiState,
    onPositionChange: (Pair<Int, Int>, Int) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pesos dos Critérios (AHP)", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    state.result?.let { ConsistencyBanner(it) }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = onContinue,
                        enabled = state.canProceed,
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Continuar", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    if (!state.canProceed) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Avanço bloqueado: ajuste os sliders para que RC ≤ 0,10.",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    "Compare os critérios dois a dois",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    "Arraste o controle para o lado do critério que considera mais importante. " +
                            "O centro significa igual importância.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
            }

            items(state.pairs) { pair ->
                PairCard(
                    left = category.criteria[pair.first].name,
                    right = category.criteria[pair.second].name,
                    position = state.positions[pair] ?: 0,
                    onChange = { onPositionChange(pair, it) }
                )
            }

            state.result?.let { result ->
                item {
                    WeightsCard(
                        names = category.criteria.map { it.name },
                        weights = result.weights
                    )
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun PairCard(left: String, right: String, position: Int, onChange: (Int) -> Unit) {
    val value = if (position >= 0) position + 1 else -position + 1
    val description = when {
        position == 0 -> "Igual importância"
        position > 0 -> "$left: importância ${AhpScale.describe(value)} sobre $right ($value)"
        else -> "$right: importância ${AhpScale.describe(value)} sobre $left ($value)"
    }
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(left, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                Text(
                    right,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f)
                )
            }
            Slider(
                value = position.toFloat(),
                onValueChange = { onChange(it.roundToInt()) },
                valueRange = AhpScale.MIN_POSITION.toFloat()..AhpScale.MAX_POSITION.toFloat(),
                steps = AhpScale.MAX_POSITION - AhpScale.MIN_POSITION - 1
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("9", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("7", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("5", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("3", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("1", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("3", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("5", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("7", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("9", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                description,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun ConsistencyBanner(result: AhpResult) {
    val ok = result.isConsistent
    val color = if (ok) ConsistentGreen else MaterialTheme.colorScheme.error
    val containerColor = if (ok) {
        ConsistentGreen.copy(alpha = 0.08f)
    } else {
        MaterialTheme.colorScheme.errorContainer
    }
    val borderColor = if (ok) ConsistentGreen.copy(alpha = 0.35f) else MaterialTheme.colorScheme.error

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp)
        ) {
            Icon(
                imageVector = if (ok) Icons.Default.CheckCircle else Icons.Default.Warning,
                contentDescription = null,
                tint = color
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (ok) "Matriz consistente (RC ≤ 0,10)" else "Alerta: Matriz inconsistente (RC > 0,10)",
                    color = if (ok) color else MaterialTheme.colorScheme.onErrorContainer,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Text(
                    text = "RC = ${"%.4f".format(result.consistencyRatio)} • IC = ${"%.4f".format(result.consistencyIndex)}" +
                            " • λmax = ${"%.4f".format(result.lambdaMax)}",
                    fontSize = 12.sp,
                    color = if (ok) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onErrorContainer
                )
                if (!ok) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Revise as comparações par a par para reduzir a inconsistência abaixo de 0,10.",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun WeightsCard(names: List<String>, weights: DoubleArray) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Pesos calculados", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(10.dp))
            names.forEachIndexed { i, name ->
                val w = weights[i].coerceIn(0.0, 1.0)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(name, fontSize = 13.sp)
                    Text("%.1f%%".format(w * 100), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(progress = { w.toFloat() }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}