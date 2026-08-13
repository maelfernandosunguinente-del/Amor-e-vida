package com.example.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AppDatabase
import com.example.data.QuoteEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DailyReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AppDatabase.getDatabase(context)
                val quote = db.quoteDao().getRandomQuote()
                showNotification(context, quote)
            } catch (e: Exception) {
                // Fallback quote
                showNotification(
                    context,
                    QuoteEntity(
                        text = "O segredo da conquista é a autenticidade e a constância nos pequenos gestos.",
                        category = "Motivacional",
                        type = QuoteEntity.TYPE_FRASE
                    )
                )
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun showNotification(context: Context, quote: QuoteEntity?) {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channelId = "daily_quote_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Cantada & Frase Diária",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Receba uma cantada ou frase motivacional todos os dias no horário escolhido."
            }
            notificationManager.createNotificationChannel(channel)
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            1001,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (quote?.type == QuoteEntity.TYPE_CANTADA) {
            "🔥 Cantada do Dia • ${quote.category}"
        } else {
            "✨ Inspiração do Dia • ${quote?.category ?: "Psicologia"}"
        }

        val text = quote?.text ?: "Abra o app para descobrir a cantada de hoje!"

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        notificationManager.notify(2002, notification)
    }
}
