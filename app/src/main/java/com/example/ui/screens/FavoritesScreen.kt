package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.QuoteEntity
import com.example.ui.MainViewModel
import com.example.ui.components.QuoteCard
import com.example.util.TtsManager

@Composable
fun FavoritesScreen(
    viewModel: MainViewModel,
    ttsManager: TtsManager,
    onNavigateToExplore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val favorites by viewModel.favoriteQuotes.collectAsStateWithLifecycle()
    var favSearchQuery by remember { mutableStateOf("") }
    var selectedFavType by remember { mutableStateOf<String?>("ALL") }

    val filteredFavorites = remember(favorites, favSearchQuery, selectedFavType) {
        favorites.filter { quote ->
            val matchesQuery = if (favSearchQuery.isBlank()) true else {
                quote.text.contains(favSearchQuery, ignoreCase = true) ||
                quote.category.contains(favSearchQuery, ignoreCase = true) ||
                (quote.title?.contains(favSearchQuery, ignoreCase = true) == true)
            }
            val matchesType = when (selectedFavType) {
                "CANTADA" -> quote.type == QuoteEntity.TYPE_CANTADA
                "FRASE" -> quote.type == QuoteEntity.TYPE_FRASE
                else -> true
            }
            matchesQuery && matchesType
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 90.dp)
        ) {
            // Header Banner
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFFF4081).copy(alpha = 0.2f),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Favorite,
                                        contentDescription = null,
                                        tint = Color(0xFFFF4081),
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }

                            Column(modifier = Modifier.padding(start = 14.dp)) {
                                Text(
                                    text = "Meus Favoritos",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                )
                                Text(
                                    text = "${favorites.size} frases e cantadas salvas no dispositivo",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Search Bar inside Favorites
            if (favorites.isNotEmpty()) {
                item {
                    OutlinedTextField(
                        value = favSearchQuery,
                        onValueChange = { favSearchQuery = it },
                        placeholder = { Text("Buscar entre favoritos...") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Buscar",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        trailingIcon = {
                            if (favSearchQuery.isNotEmpty()) {
                                IconButton(onClick = { favSearchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Limpar")
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .testTag("favorites_search_input"),
                        singleLine = true
                    )
                }

                // Sub-filter tabs
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = selectedFavType == "ALL",
                                onClick = { selectedFavType = "ALL" },
                                label = { Text("Todas (${favorites.size})") }
                            )
                        }
                        item {
                            val cantadaFavCount = favorites.count { it.type == QuoteEntity.TYPE_CANTADA }
                            FilterChip(
                                selected = selectedFavType == "CANTADA",
                                onClick = { selectedFavType = "CANTADA" },
                                label = { Text("🔥 Cantadas ($cantadaFavCount)") }
                            )
                        }
                        item {
                            val fraseFavCount = favorites.count { it.type == QuoteEntity.TYPE_FRASE }
                            FilterChip(
                                selected = selectedFavType == "FRASE",
                                onClick = { selectedFavType = "FRASE" },
                                label = { Text("💡 Psicologia & Frases ($fraseFavCount)") }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }

            // Empty State or List of Favorites
            if (favorites.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp, bottom = 40.dp, start = 16.dp, end = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFFF4081).copy(alpha = 0.1f),
                            modifier = Modifier.size(90.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = null,
                                    tint = Color(0xFFFF4081).copy(alpha = 0.5f),
                                    modifier = Modifier.size(48.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Text(
                            text = "Nenhum favorito ainda",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Toque no ícone de coração ❤️ em qualquer cantada ou frase para salvá-la aqui no seu banco local do Room!",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f)
                            ),
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = onNavigateToExplore,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("explore_quotes_button")
                        ) {
                            Text("Explorar Frases & Cantadas")
                        }
                    }
                }
            } else if (filteredFavorites.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Nenhum favorito encontrado para esta busca 🔍",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        )
                    }
                }
            } else {
                items(
                    items = filteredFavorites,
                    key = { it.id }
                ) { quote ->
                    QuoteCard(
                        quote = quote,
                        onFavoriteToggle = { viewModel.toggleFavorite(it) },
                        onSpeakText = { ttsManager.speak(it) },
                        onDeleteQuote = if (quote.isUserCreated) {
                            { viewModel.deleteQuote(it) }
                        } else null
                    )
                }
            }
        }
    }
}
