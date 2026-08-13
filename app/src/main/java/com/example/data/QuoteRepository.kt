package com.example.data

import kotlinx.coroutines.flow.Flow

class QuoteRepository(private val quoteDao: QuoteDao) {

    val allQuotes: Flow<List<QuoteEntity>> = quoteDao.getAllQuotes()
    val favoriteQuotes: Flow<List<QuoteEntity>> = quoteDao.getFavorites()
    val userQuotes: Flow<List<QuoteEntity>> = quoteDao.getUserQuotes()

    suspend fun checkAndSeedDatabase() {
        val count = quoteDao.getQuoteCount()
        if (count == 0) {
            quoteDao.insertQuotes(DefaultQuotesData.initialQuotes)
        } else {
            // Check if newer categories exist; if not, add them smoothly
            val newCategories = listOf(
                "Frases de Carreira e Sucesso",
                "Frases de Autoconfiança e Autoestima",
                "Frases de Superação e Resiliência"
            )
            for (cat in newCategories) {
                val quotesForCat = DefaultQuotesData.initialQuotes.filter { it.category == cat }
                quoteDao.insertQuotes(quotesForCat)
            }
        }
    }

    fun getQuotesByCategory(category: String): Flow<List<QuoteEntity>> {
        return quoteDao.getQuotesByCategory(category)
    }

    fun searchQuotes(query: String): Flow<List<QuoteEntity>> {
        return quoteDao.searchQuotes(query)
    }

    suspend fun getRandomQuote(): QuoteEntity? {
        return quoteDao.getRandomQuote()
    }

    suspend fun addQuote(
        text: String,
        category: String,
        type: String,
        title: String? = null,
        author: String? = null
    ): Long {
        val quote = QuoteEntity(
            text = text,
            category = category,
            type = type,
            isUserCreated = true,
            title = title,
            authorOrContext = author
        )
        return quoteDao.insertQuote(quote)
    }

    suspend fun updateQuote(quote: QuoteEntity) {
        quoteDao.updateQuote(quote)
    }

    suspend fun toggleFavorite(id: Int, isFavorite: Boolean) {
        quoteDao.toggleFavorite(id, isFavorite)
    }

    suspend fun deleteQuote(quote: QuoteEntity) {
        quoteDao.deleteQuote(quote)
    }
}
