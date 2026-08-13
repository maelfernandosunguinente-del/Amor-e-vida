package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Category
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.MainViewModel

@Composable
fun CategoriesScreen(
    viewModel: MainViewModel,
    onCategoryClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val allQuotes by viewModel.allQuotesState.collectAsStateWithLifecycle()

    val categoriesWithCounts = allQuotes
        .groupBy { it.category }
        .map { (category, quotes) ->
            CategoryItemInfo(
                name = category,
                count = quotes.size,
                emoji = getCategoryEmoji(category)
            )
        }
        .sortedByDescending { it.count }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 90.dp)
        ) {
            // Header
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Category,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.padding(start = 14.dp)) {
                            Text(
                                text = "Todas as Categorias",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Text(
                                text = "${categoriesWithCounts.size} temas de amor, psicologia e carreira",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }

            items(categoriesWithCounts) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .clickable { onCategoryClick(item.name) }
                        .testTag("category_card_${item.name}"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = item.emoji, fontSize = 24.sp)
                            Column(modifier = Modifier.padding(start = 12.dp)) {
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                )
                                Text(
                                    text = "${item.count} frases disponíveis",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.Default.ArrowForwardIos,
                            contentDescription = "Ver categoria",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

data class CategoryItemInfo(
    val name: String,
    val count: Int,
    val emoji: String
)

private fun getCategoryEmoji(category: String): String {
    return when {
        category.contains("Carreira", ignoreCase = true) || category.contains("Sucesso", ignoreCase = true) -> "💼"
        category.contains("Autoconfiança", ignoreCase = true) || category.contains("Autoestima", ignoreCase = true) -> "👑"
        category.contains("Superação", ignoreCase = true) || category.contains("Resiliência", ignoreCase = true) -> "🦅"
        category.contains("Picantes", ignoreCase = true) -> "🌶️"
        category.contains("Românticas", ignoreCase = true) -> "🌹"
        category.contains("Engraçadas", ignoreCase = true) -> "😂"
        category.contains("Diretas", ignoreCase = true) -> "🎯"
        category.contains("Trocadilhos", ignoreCase = true) -> "🧩"
        category.contains("Moçambicano", ignoreCase = true) || category.contains("Vodacom", ignoreCase = true) -> "🇲🇿"
        category.contains("Conquistar", ignoreCase = true) -> "🏹"
        category.contains("Impossível", ignoreCase = true) || category.contains("Não Correspondido", ignoreCase = true) -> "💔"
        category.contains("Seguir Em Frente", ignoreCase = true) || category.contains("Alma Leve", ignoreCase = true) -> "🕊️"
        category.contains("Amigos", ignoreCase = true) -> "🤝"
        category.contains("Motivacional", ignoreCase = true) || category.contains("Afirmação", ignoreCase = true) -> "⚡"
        category.contains("Pai", ignoreCase = true) || category.contains("Mãe", ignoreCase = true) || category.contains("Irmãos", ignoreCase = true) -> "🏡"
        category.contains("Minhas Frases", ignoreCase = true) -> "✍️"
        else -> "💬"
    }
}
