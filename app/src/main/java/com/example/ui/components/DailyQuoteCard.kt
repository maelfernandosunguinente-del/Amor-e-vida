package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.with
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.QuoteEntity
import com.example.ui.theme.GoldAccent
import com.example.util.ShareHelper

@OptIn(ExperimentalAnimationApi::class, ExperimentalLayoutApi::class)
@Composable
fun DailyQuoteCard(
    quote: QuoteEntity?,
    onShuffle: () -> Unit,
    onFavoriteToggle: (QuoteEntity) -> Unit,
    onSpeakText: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showSocialShare by remember { mutableStateOf(false) }

    val cardGradient = Brush.horizontalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.secondaryContainer
        )
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
            .testTag("daily_quote_card"),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(brush = cardGradient)
                .border(
                    width = 1.dp,
                    color = GoldAccent.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(20.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = GoldAccent.copy(alpha = 0.25f),
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = GoldAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Text(
                            text = if (quote?.type == QuoteEntity.TYPE_CANTADA) "Cantada do Dia 🔥" else "Frase do Dia 💡",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = GoldAccent
                            ),
                            modifier = Modifier.padding(start = 10.dp)
                        )
                    }

                    // Shuffle Button
                    IconButton(
                        onClick = {
                            showSocialShare = false
                            onShuffle()
                        },
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.2f), CircleShape)
                            .size(36.dp)
                            .testTag("shuffle_daily_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Nova cantada do dia",
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Animated Quote Content
                AnimatedContent(
                    targetState = quote,
                    transitionSpec = { fadeIn() with fadeOut() },
                    label = "dailyQuoteTransition"
                ) { currentQuote ->
                    if (currentQuote != null) {
                        Column {
                            Text(
                                text = "“${currentQuote.text}”",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 18.sp,
                                    lineHeight = 26.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontStyle = FontStyle.Italic,
                                    color = Color.White
                                )
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "#${currentQuote.category}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = GoldAccent.copy(alpha = 0.9f)
                                )
                            )
                        }
                    } else {
                        Text(
                            text = "A carregar a melhor cantada para o teu dia...",
                            style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.8f))
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Bottom Action Row
                if (quote != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    ShareHelper.copyToClipboard(context, quote.text)
                                },
                                modifier = Modifier.testTag("copy_daily_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copiar",
                                    tint = Color.White
                                )
                            }

                            IconButton(
                                onClick = { showSocialShare = !showSocialShare },
                                modifier = Modifier.testTag("share_daily_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Partilhar",
                                    tint = if (showSocialShare) GoldAccent else Color.White
                                )
                            }

                            IconButton(
                                onClick = { onSpeakText(quote.text) },
                                modifier = Modifier.testTag("speak_daily_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VolumeUp,
                                    contentDescription = "Ouvir",
                                    tint = Color.White
                                )
                            }
                        }

                        IconButton(
                            onClick = { onFavoriteToggle(quote) },
                            modifier = Modifier.testTag("favorite_daily_button")
                        ) {
                            Icon(
                                imageVector = if (quote.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favoritar",
                                tint = if (quote.isFavorite) Color(0xFFFF4081) else Color.White
                            )
                        }
                    }

                    // Social Share Row for Daily Quote
                    AnimatedVisibility(
                        visible = showSocialShare,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                                .background(
                                    Color.Black.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "Partilhar nas redes:",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White.copy(alpha = 0.9f)
                                ),
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                SocialShareChip(
                                    label = "WhatsApp",
                                    bgColor = Color(0xFF25D366),
                                    textColor = Color.White,
                                    iconText = "💬",
                                    onClick = { ShareHelper.shareToWhatsApp(context, quote.text) }
                                )

                                SocialShareChip(
                                    label = "Instagram",
                                    bgColor = Color(0xFFE1306C),
                                    textColor = Color.White,
                                    iconText = "📸",
                                    onClick = { ShareHelper.shareToInstagram(context, quote.text) }
                                )

                                SocialShareChip(
                                    label = "Twitter / X",
                                    bgColor = Color(0xFF1DA1F2),
                                    textColor = Color.White,
                                    iconText = "🐦",
                                    onClick = { ShareHelper.shareToTwitter(context, quote.text) }
                                )

                                SocialShareChip(
                                    label = "Facebook",
                                    bgColor = Color(0xFF1877F2),
                                    textColor = Color.White,
                                    iconText = "📘",
                                    onClick = { ShareHelper.shareToFacebook(context, quote.text) }
                                )

                                SocialShareChip(
                                    label = "Outros...",
                                    bgColor = Color.White.copy(alpha = 0.2f),
                                    textColor = Color.White,
                                    iconText = "✨",
                                    onClick = { ShareHelper.shareGeneric(context, quote.text) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
