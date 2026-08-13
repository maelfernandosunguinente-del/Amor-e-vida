package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quotes")
data class QuoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val text: String,
    val category: String, // e.g. "Picantes", "Românticas", "Frases de Carreira e Sucesso", "Minhas Frases", etc.
    val type: String = TYPE_CANTADA, // "CANTADA" or "FRASE"
    val isFavorite: Boolean = false,
    val isUserCreated: Boolean = false,
    val title: String? = null,
    val authorOrContext: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val TYPE_CANTADA = "CANTADA"
        const val TYPE_FRASE = "FRASE"
    }
}
