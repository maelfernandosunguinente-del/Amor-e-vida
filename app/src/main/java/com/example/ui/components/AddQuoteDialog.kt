package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.QuoteEntity

@Composable
fun AddQuoteDialog(
    onDismiss: () -> Unit,
    onAddQuote: (title: String?, text: String, category: String, type: String) -> Unit,
    categories: List<String>,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf("") }
    var text by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Minhas Frases") }
    var selectedType by remember { mutableStateOf(QuoteEntity.TYPE_CANTADA) }
    var customCategory by remember { mutableStateOf("") }
    var isCustomCategory by remember { mutableStateOf(false) }

    val presetCategories = remember {
        listOf(
            "Minhas Frases",
            "Frases de Carreira e Sucesso",
            "Frases de Autoconfiança e Autoestima",
            "Frases de Superação e Resiliência",
            "Românticas",
            "Picantes & Duplo Sentido",
            "Conquistar Alguém",
            "Engraçadas",
            "Trocadilhos",
            "Diretas",
            "Estilo Moçambicano",
            "Amor Vodacom",
            "Motivacional"
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("add_quote_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp)
            ) {
                Text(
                    text = "Criar Nova Frase ✍️",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Title Input
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Nome / Título da frase (opcional)") },
                    placeholder = { Text("Ex: Cantada para o Crush") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_quote_title_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Content Input
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Texto da cantada ou frase *") },
                    placeholder = { Text("Escreva aqui...") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_quote_text_input"),
                    minLines = 3,
                    maxLines = 5
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Type selector
                Text(
                    text = "Tipo de Conteúdo:",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedType == QuoteEntity.TYPE_CANTADA,
                        onClick = { selectedType = QuoteEntity.TYPE_CANTADA },
                        label = { Text("🔥 Cantada") }
                    )
                    FilterChip(
                        selected = selectedType == QuoteEntity.TYPE_FRASE,
                        onClick = { selectedType = QuoteEntity.TYPE_FRASE },
                        label = { Text("💡 Frase / Reflexão") }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Category presets scroll
                Text(
                    text = "Categoria:",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )

                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(presetCategories) { cat ->
                        FilterChip(
                            selected = !isCustomCategory && selectedCategory == cat,
                            onClick = {
                                isCustomCategory = false
                                selectedCategory = cat
                            },
                            label = { Text(cat, fontSize = 12.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = if (isCustomCategory) customCategory else selectedCategory,
                    onValueChange = {
                        isCustomCategory = true
                        customCategory = it
                    },
                    label = { Text("Ou digite uma categoria personalizada") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancelar")
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Button(
                        onClick = {
                            if (text.isNotBlank()) {
                                val cat = if (isCustomCategory && customCategory.isNotBlank()) {
                                    customCategory.trim()
                                } else {
                                    selectedCategory.ifBlank { "Minhas Frases" }
                                }
                                onAddQuote(
                                    title.trim().ifBlank { null },
                                    text.trim(),
                                    cat,
                                    selectedType
                                )
                                onDismiss()
                            }
                        },
                        enabled = text.isNotBlank(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("save_quote_button")
                    ) {
                        Text("Salvar Frase")
                    }
                }
            }
        }
    }
}
