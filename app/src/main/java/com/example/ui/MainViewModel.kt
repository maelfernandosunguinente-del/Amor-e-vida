package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.QuoteEntity
import com.example.data.QuoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

enum class TypeFilter(val displayName: String) {
    ALL("Todas"),
    CANTADAS("Cantadas"),
    FRASES("Psicologia & Frases"),
    FAVORITES("Favoritos ❤️")
}

enum class HomeNavTab {
    EXPLORE,
    BLOG,
    FAVORITES,
    MY_QUOTES,
    CATEGORIES
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: QuoteRepository
    
    val currentNavTab = MutableStateFlow(HomeNavTab.EXPLORE)
    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow<String?>(null)
    val selectedTypeFilter = MutableStateFlow(TypeFilter.ALL)
    val isDarkMode = MutableStateFlow(true)

    val dailyQuote = MutableStateFlow<QuoteEntity?>(null)

    init {
        val dao = AppDatabase.getDatabase(application).quoteDao()
        repository = QuoteRepository(dao)

        viewModelScope.launch {
            repository.checkAndSeedDatabase()
        }
    }

    private val allQuotesFlow = repository.allQuotes

    val allQuotesState: StateFlow<List<QuoteEntity>> = allQuotesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val favoriteQuotes: StateFlow<List<QuoteEntity>> = repository.favoriteQuotes.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val userQuotes: StateFlow<List<QuoteEntity>> = repository.userQuotes.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val filteredQuotes: StateFlow<List<QuoteEntity>> = combine(
        allQuotesFlow,
        searchQuery,
        selectedCategory,
        selectedTypeFilter
    ) { quotes, query, category, typeFilter ->
        
        // Initial daily quote selection if not yet set
        if (dailyQuote.value == null && quotes.isNotEmpty()) {
            val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
            dailyQuote.value = quotes[dayOfYear % quotes.size]
        }

        quotes.filter { quote ->
            val matchesQuery = if (query.isBlank()) true else {
                quote.text.contains(query, ignoreCase = true) ||
                quote.category.contains(query, ignoreCase = true) ||
                (quote.title?.contains(query, ignoreCase = true) == true)
            }

            val matchesCategory = if (category == null || category == "Todas") true else {
                quote.category.equals(category, ignoreCase = true)
            }

            val matchesType = when (typeFilter) {
                TypeFilter.ALL -> true
                TypeFilter.CANTADAS -> quote.type == QuoteEntity.TYPE_CANTADA
                TypeFilter.FRASES -> quote.type == QuoteEntity.TYPE_FRASE
                TypeFilter.FAVORITES -> quote.isFavorite
            }

            matchesQuery && matchesCategory && matchesType
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val categoriesList: StateFlow<List<String>> = allQuotesFlow.combine(selectedTypeFilter) { quotes, typeFilter ->
        val filteredByType = when (typeFilter) {
            TypeFilter.ALL -> quotes
            TypeFilter.CANTADAS -> quotes.filter { it.type == QuoteEntity.TYPE_CANTADA }
            TypeFilter.FRASES -> quotes.filter { it.type == QuoteEntity.TYPE_FRASE }
            TypeFilter.FAVORITES -> quotes.filter { it.isFavorite }
        }
        val categories = filteredByType.map { it.category }.distinct().sorted()
        listOf("Todas") + categories
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = listOf("Todas")
    )

    val favoriteCount: StateFlow<Int> = repository.favoriteQuotes.combine(allQuotesFlow) { favs, _ ->
        favs.size
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    fun onNavTabSelected(tab: HomeNavTab) {
        currentNavTab.value = tab
    }

    fun onSearchQueryChanged(query: String) {
        searchQuery.value = query
    }

    fun onCategorySelected(category: String?) {
        selectedCategory.value = if (category == "Todas") null else category
    }

    fun onCategoryClickedFromList(category: String) {
        selectedCategory.value = category
        currentNavTab.value = HomeNavTab.EXPLORE
    }

    fun onTypeFilterSelected(filter: TypeFilter) {
        selectedTypeFilter.value = filter
    }

    fun toggleFavorite(quote: QuoteEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(quote.id, !quote.isFavorite)
        }
    }

    fun shuffleDailyQuote() {
        viewModelScope.launch {
            val quotes = filteredQuotes.value
            if (quotes.isNotEmpty()) {
                dailyQuote.value = quotes.random()
            }
        }
    }

    fun addCustomQuote(
        text: String,
        category: String,
        type: String,
        title: String? = null,
        author: String? = null
    ) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.addQuote(
                text = text.trim(),
                category = category.ifBlank { "Minhas Frases" },
                type = type,
                title = title,
                author = author
            )
        }
    }

    fun updateQuote(quote: QuoteEntity) {
        viewModelScope.launch {
            repository.updateQuote(quote)
        }
    }

    fun deleteQuote(quote: QuoteEntity) {
        viewModelScope.launch {
            repository.deleteQuote(quote)
        }
    }

    fun toggleDarkMode() {
        isDarkMode.value = !isDarkMode.value
    }
}
