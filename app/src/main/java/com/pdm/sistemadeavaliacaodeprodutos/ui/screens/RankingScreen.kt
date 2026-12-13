package com.pdm.sistemadeavaliacaodeprodutos.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.pdm.sistemadeavaliacaodeprodutos.data.model.DecisionResult
import java.util.Locale

private val GoldContainer = Color(0xFFFFF8DC)
private val GoldAccent = Color(0xFFD4AF37)
private val SilverContainer = Color(0xFFF1F3F6)
private val BronzeContainer = Color(0xFFFBE9E7)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RankingScreen(
    results: List<DecisionResult>,
    onOpenProductDetail: (String) -> Unit,
    onNewEvaluation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val orderedResults = results.sortedBy { it.rankPosition }
    val winner = orderedResults.firstOrNull()
    val podium = orderedResults.take(3)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Ranking TOPSIS & AHP",
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 3.dp,
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onNewEvaluation,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Nova avaliação")
                    }
                }
            }
        }
    ) { innerPadding ->
        if (orderedResults.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Nenhum resultado disponível para exibir.",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = onNewEvaluation) {
                    Text("Nova avaliação")
                }
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (winner != null) {
                item(key = "winner_card") {
                    WinnerHighlightCard(
                        result = winner,
                        onClick = { onOpenProductDetail(winner.product.id) }
                    )
                }
            }

            if (podium.isNotEmpty()) {
                item(key = "podium_section") {
                    PodiumSection(
                        podiumItems = podium,
                        onOpenProductDetail = onOpenProductDetail
                    )
                }
            }

            item(key = "ranking_header") {
                Text(
                    text = "Classificação completa (TOPSIS vs. AHP)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(
                items = orderedResults,
                key = { it.product.id.ifBlank { "${it.rankPosition}_${it.product.name}" } }
            ) { item ->
                RankingItemCard(
                    result = item,
                    isWinner = item.rankPosition == 1,
                    onClick = { onOpenProductDetail(item.product.id) }
                )
            }
        }
    }
}

@Composable
private fun WinnerHighlightCard(
    result: DecisionResult,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = GoldContainer),
        border = BorderStroke(2.dp, GoldAccent),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = "Vencedor",
                        tint = GoldAccent,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "1º LUGAR • MELHOR OPÇÃO",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF7A5A00)
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = GoldAccent
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                ProductPhotoThumbnail(
                    name = result.product.name,
                    imageUrl = result.product.imageUrl,
                    size = 56.dp,
                    circle = true
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = result.product.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F1B00)
                    )
                    if (result.product.model.isNotBlank() || result.product.manufacturer.isNotBlank()) {
                        Text(
                            text = listOf(result.product.manufacturer, result.product.model)
                                .filter { it.isNotBlank() }
                                .joinToString(" • "),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF4D4200)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            MetricsComparisonRow(result = result)

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Toque para ver os detalhes do produto vencedor",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF7A5A00)
            )
        }
    }
}

@Composable
private fun PodiumSection(
    podiumItems: List<DecisionResult>,
    onOpenProductDetail: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Pódio",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            podiumItems.forEach { item ->
                val bgColor = when (item.rankPosition) {
                    1 -> GoldContainer
                    2 -> SilverContainer
                    else -> BronzeContainer
                }
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onOpenProductDetail(item.product.id) },
                    colors = CardDefaults.cardColors(containerColor = bgColor)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (item.rankPosition == 1) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = GoldAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                            }
                            Text(
                                text = "#${item.rankPosition}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        ProductPhotoThumbnail(
                            name = item.product.name,
                            imageUrl = item.product.imageUrl,
                            size = 42.dp,
                            circle = true
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = item.product.name,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                        Text(
                            text = "CCi: ${formatScore(item.closenessCoefficient)}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RankingItemCard(
    result: DecisionResult,
    isWinner: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isWinner) GoldContainer else MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = if (isWinner) BorderStroke(1.dp, GoldAccent) else null
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "${result.rankPosition}º",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (isWinner) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    ProductPhotoThumbnail(
                        name = result.product.name,
                        imageUrl = result.product.imageUrl,
                        size = 40.dp,
                        circle = false
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = result.product.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        if (result.product.model.isNotBlank()) {
                            Text(
                                text = result.product.model,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))
            MetricsComparisonRow(result = result)
        }
    }
}

@Composable
private fun ProductPhotoThumbnail(
    name: String,
    imageUrl: String,
    size: Dp,
    circle: Boolean
) {
    var loadFailed by remember(imageUrl) { mutableStateOf(false) }
    val shape = if (circle) CircleShape else RoundedCornerShape(8.dp)
    val initials = remember(name) {
        name.trim()
            .split("\\s+".toRegex())
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "?" }
    }

    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        if (imageUrl.isNotBlank() && !loadFailed) {
            AsyncImage(
                model = imageUrl,
                contentDescription = "Foto de $name",
                contentScale = ContentScale.Crop,
                onError = { loadFailed = true },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = initials,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun MetricsComparisonRow(result: DecisionResult) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        MetricColumn(label = "TOPSIS (CCi)", value = formatScore(result.closenessCoefficient))
        MetricColumn(label = "d⁺ / d⁻", value = "${formatScore(result.distanceToIdeal)} / ${formatScore(result.distanceToAntiIdeal)}")
        MetricColumn(label = "Score AHP", value = formatScore(result.ahpScore))
    }
}

@Composable
private fun MetricColumn(
    label: String,
    value: String
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private fun formatScore(value: Double): String {
    return String.format(Locale.US, "%.4f", value)
}