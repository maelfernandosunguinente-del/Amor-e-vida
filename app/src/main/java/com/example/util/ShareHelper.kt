package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object ShareHelper {

    private const val APP_PROMOTION = "\n\n✨ Compartilhado via App Paquera & Frases"

    fun copyToClipboard(context: Context, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Frase", text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "Copiado para a área de transferência! 📋", Toast.LENGTH_SHORT).show()
    }

    fun shareGeneric(context: Context, text: String) {
        val fullText = text + APP_PROMOTION
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, fullText)
        }
        context.startActivity(Intent.createChooser(intent, "Partilhar frase via"))
    }

    fun shareToWhatsApp(context: Context, text: String) {
        val fullText = text + APP_PROMOTION
        try {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                setPackage("com.whatsapp")
                putExtra(Intent.EXTRA_TEXT, fullText)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            // Fallback to web link / general share if WhatsApp is not installed
            try {
                val url = "https://api.whatsapp.com/send?text=" + Uri.encode(fullText)
                val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                context.startActivity(browserIntent)
            } catch (ex: Exception) {
                shareGeneric(context, text)
            }
        }
    }

    fun shareToTwitter(context: Context, text: String) {
        val fullText = text + " #PaqueraEFrases"
        try {
            val tweetUrl = "https://twitter.com/intent/tweet?text=" + Uri.encode(fullText)
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(tweetUrl))
            context.startActivity(intent)
        } catch (e: Exception) {
            shareGeneric(context, text)
        }
    }

    fun shareToFacebook(context: Context, text: String) {
        val fullText = text + APP_PROMOTION
        try {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                setPackage("com.facebook.katana")
                putExtra(Intent.EXTRA_TEXT, fullText)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            shareGeneric(context, text)
        }
    }

    fun shareToInstagram(context: Context, text: String) {
        // Copy to clipboard first so user can paste on Stories/Feed, then open Instagram
        copyToClipboard(context, text)
        Toast.makeText(context, "Texto copiado! Abrindo Instagram para postar... 📸", Toast.LENGTH_LONG).show()
        try {
            val intent = context.packageManager.getLaunchIntentForPackage("com.instagram.android")
            if (intent != null) {
                context.startActivity(intent)
            } else {
                val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://instagram.com"))
                context.startActivity(browserIntent)
            }
        } catch (e: Exception) {
            shareGeneric(context, text)
        }
    }
}
