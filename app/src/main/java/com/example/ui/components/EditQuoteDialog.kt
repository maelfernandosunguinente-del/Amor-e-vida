package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
fun EditQuoteDialog(
    quote: QuoteEntity,
    onDismiss: () -> Unit,
    onSaveQuote: (QuoteEntity) -> Unit,
    categories: List<String>,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf(quote.title ?: "") }
    var text by remember { mutableStateOf(quote.text) }
    var selectedCategory by remember { mutableStateOf(quote.category) }
    var selectedType by remember { mutableStateOf(quote.type) }
    var customCategory by remember { mutableStateOf("") }
    var isUsingCustomCategory by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("edit_quote_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp)
            ) {
                Text(
                    text = "Editar Minha Frase ✍️",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Title (Optional)
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título da frase (opcional)") },
                    placeholder = { Text("Ex: Segredo da Paquera") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Text Field
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Texto da cantada ou frase *") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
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
                        label = { Text("💡 Frase / Psicologia") }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Category selection
                OutlinedTextField(
                    value = if (isUsingCustomCategory) customCategory else selectedCategory,
                    onValueChange = {
                        isUsingCustomCategory = true
                        customCategory = it
                    },
                    label = { Text("Categoria") },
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
                                val cat = if (isUsingCustomCategory && customCategory.isNotBlank()) {
                                    customCategory.trim()
                                } else {
                                    selectedCategory.ifBlank { "Minhas Frases" }
                                }
                                onSaveQuote(
                                    quote.copy(
                                        title = title.trim().ifBlank { null },
                                        text = text.trim(),
                                        category = cat,
                                        type = selectedType
                                    )
                                )
                                onDismiss()
                            }
                        },
                        enabled = text.isNotBlank(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text("Salvar Alterações")
                    }
                }
            }
        }
    }
}
