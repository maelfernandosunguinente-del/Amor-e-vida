package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.QuoteEntity
import com.example.util.ShareHelper

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuoteCard(
    quote: QuoteEntity,
    onFavoriteToggle: (QuoteEntity) -> Unit,
    onSpeakText: (String) -> Unit,
    onEditQuote: ((QuoteEntity) -> Unit)? = null,
    onDeleteQuote: ((QuoteEntity) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showSocialShare by remember { mutableStateOf(false) }

    val heartScale by animateFloatAsState(
        targetValue = if (quote.isFavorite) 1.25f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "heartScale"
    )

    val favoriteColor by animateColorAsState(
        targetValue = if (quote.isFavorite) Color(0xFFFF4081) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
        label = "favoriteColor"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .testTag("quote_card_${quote.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Header Row: Category Badge, Title / Author & User Tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    Text(
                        text = quote.category,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                if (quote.isUserCreated) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = "Minha Frase ✍️",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.tertiary,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                } else if (!quote.authorOrContext.isNullOrBlank()) {
                    Text(
                        text = quote.authorOrContext,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }

            if (!quote.title.isNullOrBlank()) {
                Text(
                    text = quote.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Quote Text
            Text(
                text = "“${quote.text}”",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 17.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Medium,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Copy Button
                    IconButton(
                        onClick = {
                            ShareHelper.copyToClipboard(context, quote.text)
                        },
                        modifier = Modifier.testTag("copy_button_${quote.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copiar frase",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Social Share Toggle Button
                    IconButton(
                        onClick = { showSocialShare = !showSocialShare },
                        modifier = Modifier.testTag("share_button_${quote.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Partilhar frase nas redes",
                            tint = if (showSocialShare) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Speak/TTS Button
                    IconButton(
                        onClick = {
                            onSpeakText(quote.text)
                        },
                        modifier = Modifier.testTag("speak_button_${quote.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "Ouvir áudio",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (quote.isUserCreated && onEditQuote != null) {
                        IconButton(
                            onClick = { onEditQuote(quote) },
                            modifier = Modifier.testTag("edit_button_${quote.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Editar frase",
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f)
                            )
                        }
                    }

                    if (quote.isUserCreated && onDeleteQuote != null) {
                        IconButton(
                            onClick = { onDeleteQuote(quote) },
                            modifier = Modifier.testTag("delete_button_${quote.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Eliminar frase",
                                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                            )
                        }
                    }

                    // Favorite Button
                    IconButton(
                        onClick = { onFavoriteToggle(quote) },
                        modifier = Modifier
                            .scale(heartScale)
                            .testTag("favorite_button_${quote.id}")
                    ) {
                        Icon(
                            imageVector = if (quote.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favoritar",
                            tint = favoriteColor
                        )
                    }
                }
            }

            // Direct Social Media Sharing Row (WhatsApp, Instagram, Twitter, Facebook, Generic)
            AnimatedVisibility(
                visible = showSocialShare,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                        .background(
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .padding(10.dp)
                ) {
                    Text(
                        text = "Compartilhar diretamente:",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // WhatsApp
                        SocialShareChip(
                            label = "WhatsApp",
                            bgColor = Color(0xFF25D366),
                            textColor = Color.White,
                            iconText = "💬",
                            onClick = { ShareHelper.shareToWhatsApp(context, quote.text) }
                        )

                        // Instagram
                        SocialShareChip(
                            label = "Instagram",
                            bgColor = Color(0xFFE1306C),
                            textColor = Color.White,
                            iconText = "📸",
                            onClick = { ShareHelper.shareToInstagram(context, quote.text) }
                        )

                        // Twitter / X
                        SocialShareChip(
                            label = "Twitter / X",
                            bgColor = Color(0xFF1DA1F2),
                            textColor = Color.White,
                            iconText = "🐦",
                            onClick = { ShareHelper.shareToTwitter(context, quote.text) }
                        )

                        // Facebook
                        SocialShareChip(
                            label = "Facebook",
                            bgColor = Color(0xFF1877F2),
                            textColor = Color.White,
                            iconText = "📘",
                            onClick = { ShareHelper.shareToFacebook(context, quote.text) }
                        )

                        // Mais Opções
                        SocialShareChip(
                            label = "Outros...",
                            bgColor = MaterialTheme.colorScheme.secondaryContainer,
                            textColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            iconText = "✨",
                            onClick = { ShareHelper.shareGeneric(context, quote.text) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SocialShareChip(
    label: String,
    bgColor: Color,
    textColor: Color,
    iconText: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        modifier = Modifier.clickable { onClick() }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(text = iconText, fontSize = 13.sp)
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
            )
        }
    }
}
