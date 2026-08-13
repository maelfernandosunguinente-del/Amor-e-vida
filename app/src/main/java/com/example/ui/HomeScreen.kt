package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AddQuoteDialog
import com.example.ui.components.DailyQuoteCard
import com.example.ui.components.EditQuoteDialog
import com.example.ui.components.FilterHeader
import com.example.ui.components.QuoteCard
import com.example.ui.components.ReminderSettingsDialog
import com.example.ui.components.SettingsDialog
import com.example.ui.screens.BlogScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.MyQuotesScreen
import com.example.util.TtsManager

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    ttsManager: TtsManager,
    modifier: Modifier = Modifier
) {
    val currentTab by viewModel.currentNavTab.collectAsStateWithLifecycle()
    val filteredQuotes by viewModel.filteredQuotes.collectAsStateWithLifecycle()
    val dailyQuote by viewModel.dailyQuote.collectAsStateWithLifecycle()
    val categories by viewModel.categoriesList.collectAsStateWithLifecycle()
    val favoriteCount by viewModel.favoriteCount.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedTypeFilter by viewModel.selectedTypeFilter.collectAsStateWithLifecycle()
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }
    var showReminderDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var editingQuote by remember { mutableStateOf<com.example.data.QuoteEntity?>(null) }

    val statusBarPadding = WindowInsets.statusBars.asPaddingValues()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                modifier = Modifier.testTag("main_bottom_nav")
            ) {
                // Tab 1: Explorar
                NavigationBarItem(
                    selected = currentTab == HomeNavTab.EXPLORE,
                    onClick = { viewModel.onNavTabSelected(HomeNavTab.EXPLORE) },
                    icon = { Icon(Icons.Default.Explore, contentDescription = "Explorar") },
                    label = { Text("Explorar", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("nav_tab_explore")
                )

                // Tab 2: Artigos & Blog
                NavigationBarItem(
                    selected = currentTab == HomeNavTab.BLOG,
                    onClick = { viewModel.onNavTabSelected(HomeNavTab.BLOG) },
                    icon = { Icon(Icons.Default.MenuBook, contentDescription = "Artigos") },
                    label = { Text("Artigos", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("nav_tab_blog")
                )

                // Tab 3: Favoritos (com contador)
                NavigationBarItem(
                    selected = currentTab == HomeNavTab.FAVORITES,
                    onClick = { viewModel.onNavTabSelected(HomeNavTab.FAVORITES) },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (favoriteCount > 0) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color(0xFFFF4081)
                                    ) {
                                        Text(
                                            text = "$favoriteCount",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp
                                            ),
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Favorite, contentDescription = "Favoritos")
                        }
                    },
                    label = { Text("Favoritos", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFFFF4081),
                        selectedTextColor = Color(0xFFFF4081),
                        indicatorColor = Color(0xFFFF4081).copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.testTag("nav_tab_favorites")
                )

                // Tab 4: Minhas Frases
                NavigationBarItem(
                    selected = currentTab == HomeNavTab.MY_QUOTES,
                    onClick = { viewModel.onNavTabSelected(HomeNavTab.MY_QUOTES) },
                    icon = { Icon(Icons.Default.EditNote, contentDescription = "Minhas Frases") },
                    label = { Text("Minhas", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("nav_tab_my_quotes")
                )

                // Tab 5: Categorias
                NavigationBarItem(
                    selected = currentTab == HomeNavTab.CATEGORIES,
                    onClick = { viewModel.onNavTabSelected(HomeNavTab.CATEGORIES) },
                    icon = { Icon(Icons.Default.Category, contentDescription = "Categorias") },
                    label = { Text("Temas", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.secondary,
                        selectedTextColor = MaterialTheme.colorScheme.secondary,
                        indicatorColor = MaterialTheme.colorScheme.secondaryContainer
                    ),
                    modifier = Modifier.testTag("nav_tab_categories")
                )
            }
        },
        floatingActionButton = {
            if (currentTab == HomeNavTab.EXPLORE) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = CircleShape,
                    modifier = Modifier.testTag("add_quote_fab")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Adicionar frase"
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(
                    top = statusBarPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding()
                )
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Global App Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Psychology,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.padding(start = 10.dp)) {
                            Text(
                                text = "Paquera & Frases",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 19.sp,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            )
                            Text(
                                text = "${ttsManager.currentLanguage.flag} Voz ${ttsManager.currentGender.displayName}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f)
                                )
                            )
                        }
                    }

                    // Top Action Icons: Settings (Definições), Reminder, Theme
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { showSettingsDialog = true },
                            modifier = Modifier.testTag("open_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Definições",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        IconButton(
                            onClick = { showReminderDialog = true },
                            modifier = Modifier.testTag("notification_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = "Lembrete Diário",
                                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                            )
                        }

                        IconButton(
                            onClick = { viewModel.toggleDarkMode() },
                            modifier = Modifier.testTag("toggle_dark_mode_button")
                        ) {
                            Icon(
                                imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Alternar Tema",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }

                // Main Content Switching by Selected Nav Tab
                when (currentTab) {
                    HomeNavTab.EXPLORE -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 6.dp,
                                bottom = 80.dp
                            )
                        ) {
                            // Cantada / Frase do Dia Hero Banner
                            item {
                                DailyQuoteCard(
                                    quote = dailyQuote,
                                    onShuffle = { viewModel.shuffleDailyQuote() },
                                    onFavoriteToggle = { viewModel.toggleFavorite(it) },
                                    onSpeakText = { ttsManager.speak(it) }
                                )
                            }

                            // Filter & Search Header
                            item {
                                Spacer(modifier = Modifier.height(6.dp))
                                FilterHeader(
                                    searchQuery = searchQuery,
                                    onSearchQueryChanged = { viewModel.onSearchQueryChanged(it) },
                                    selectedTypeFilter = selectedTypeFilter,
                                    onTypeFilterSelected = { viewModel.onTypeFilterSelected(it) },
                                    categories = categories,
                                    selectedCategory = selectedCategory,
                                    onCategorySelected = { viewModel.onCategorySelected(it) }
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                            }

                            // Results Count Label
                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${filteredQuotes.size} frases e cantadas disponíveis",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                                        )
                                    )
                                }
                            }

                            // Quote List Items
                            if (filteredQuotes.isEmpty()) {
                                item {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 40.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "Nenhuma frase encontrada 🔍",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "Tente outra palavra-chave ou crie a sua própria cantada com o botão (+)",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                                            )
                                        )
                                    }
                                }
                            } else {
                                items(
                                    items = filteredQuotes,
                                    key = { it.id }
                                ) { quote ->
                                    QuoteCard(
                                        quote = quote,
                                        onFavoriteToggle = { viewModel.toggleFavorite(it) },
                                        onSpeakText = { ttsManager.speak(it) },
                                        onEditQuote = if (quote.isUserCreated) {
                                            { editingQuote = it }
                                        } else null,
                                        onDeleteQuote = if (quote.isUserCreated) {
                                            { viewModel.deleteQuote(it) }
                                        } else null
                                    )
                                }
                            }
                        }
                    }

                    HomeNavTab.BLOG -> {
                        BlogScreen(
                            ttsManager = ttsManager
                        )
                    }

                    HomeNavTab.FAVORITES -> {
                        FavoritesScreen(
                            viewModel = viewModel,
                            ttsManager = ttsManager,
                            onNavigateToExplore = { viewModel.onNavTabSelected(HomeNavTab.EXPLORE) }
                        )
                    }

                    HomeNavTab.MY_QUOTES -> {
                        MyQuotesScreen(
                            viewModel = viewModel,
                            ttsManager = ttsManager
                        )
                    }

                    HomeNavTab.CATEGORIES -> {
                        CategoriesScreen(
                            viewModel = viewModel,
                            onCategoryClick = { selectedCat ->
                                viewModel.onCategoryClickedFromList(selectedCat)
                            }
                        )
                    }
                }
            }
        }

        // Add Quote Dialog
        if (showAddDialog) {
            AddQuoteDialog(
                onDismiss = { showAddDialog = false },
                onAddQuote = { title, text, category, type ->
                    viewModel.addCustomQuote(text = text, category = category, type = type, title = title)
                },
                categories = categories
            )
        }

        // Edit Quote Dialog
        editingQuote?.let { quoteToEdit ->
            EditQuoteDialog(
                quote = quoteToEdit,
                onDismiss = { editingQuote = null },
                onSaveQuote = { updated ->
                    viewModel.updateQuote(updated)
                },
                categories = categories
            )
        }

        // Reminder / Notification Settings Dialog
        if (showReminderDialog) {
            ReminderSettingsDialog(
                onDismiss = { showReminderDialog = false }
            )
        }

        // Settings / Definições Dialog
        if (showSettingsDialog) {
            SettingsDialog(
                ttsManager = ttsManager,
                onDismiss = { showSettingsDialog = false }
            )
        }
    }
}
