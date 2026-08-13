package com.example.util

import android.content.Context
import android.content.SharedPreferences
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import android.util.Log
import java.util.Locale

enum class VoiceGender(val displayName: String, val emoji: String) {
    FEMALE("Voz Feminina", "👩"),
    MALE("Voz Masculina", "👨")
}

enum class AppLanguage(val code: String, val country: String, val displayName: String, val flag: String) {
    PORTUGUESE("pt", "PT", "Português", "🇵🇹"),
    ENGLISH("en", "US", "English", "🇺🇸"),
    SPANISH("es", "ES", "Español", "🇪🇸")
}

class TtsManager(private val context: Context) : TextToSpeech.OnInitListener {

    private val prefs: SharedPreferences = context.getSharedPreferences("app_tts_settings", Context.MODE_PRIVATE)

    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var isInitialized = false

    var currentGender: VoiceGender = VoiceGender.valueOf(
        prefs.getString(KEY_VOICE_GENDER, VoiceGender.FEMALE.name) ?: VoiceGender.FEMALE.name
    )
        private set

    var currentLanguage: AppLanguage = AppLanguage.values().find {
        it.code == prefs.getString(KEY_LANGUAGE, AppLanguage.PORTUGUESE.code)
    } ?: AppLanguage.PORTUGUESE
        private set

    var speechRate: Float = prefs.getFloat(KEY_SPEECH_RATE, 1.0f)
        private set

    var speechPitch: Float = prefs.getFloat(KEY_SPEECH_PITCH, 1.15f)
        private set

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isInitialized = true
            applyCurrentConfiguration()
        } else {
            Log.e("TtsManager", "TTS initialization failed with status $status")
        }
    }

    private fun applyCurrentConfiguration() {
        if (!isInitialized || tts == null) return

        try {
            val locale = when (currentLanguage) {
                AppLanguage.PORTUGUESE -> {
                    val ptPt = Locale("pt", "PT")
                    val res = tts?.setLanguage(ptPt)
                    if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                        Locale("pt", "BR")
                    } else ptPt
                }
                AppLanguage.ENGLISH -> Locale("en", "US")
                AppLanguage.SPANISH -> Locale("es", "ES")
            }

            tts?.language = locale

            // Attempt to find a system voice matching gender
            val voices = tts?.voices
            if (!voices.isNullOrEmpty()) {
                val targetGenderKey = if (currentGender == VoiceGender.FEMALE) "female" else "male"
                val match = voices.find { voice ->
                    val voiceName = voice.name.lowercase()
                    voice.locale.language == locale.language && voiceName.contains(targetGenderKey)
                } ?: voices.find { voice ->
                    voice.locale.language == locale.language
                }

                if (match != null) {
                    try {
                        tts?.voice = match
                    } catch (e: Exception) {
                        Log.w("TtsManager", "Failed to set explicit voice", e)
                    }
                }
            }

            // Adjust pitch according to gender for natural acoustics
            val basePitch = if (currentGender == VoiceGender.FEMALE) {
                // Higher, brighter pitch for feminine voice
                if (speechPitch < 1.0f) 1.15f else speechPitch
            } else {
                // Deeper, resonant pitch for masculine voice
                if (speechPitch > 1.0f) 0.82f else speechPitch
            }

            tts?.setPitch(basePitch)
            tts?.setSpeechRate(speechRate)
        } catch (e: Exception) {
            Log.e("TtsManager", "Error applying TTS configuration", e)
        }
    }

    fun setLanguage(language: AppLanguage) {
        currentLanguage = language
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
        applyCurrentConfiguration()
    }

    fun setGender(gender: VoiceGender) {
        currentGender = gender
        // Default appropriate pitch for gender if reset
        val defaultPitch = if (gender == VoiceGender.FEMALE) 1.15f else 0.82f
        speechPitch = defaultPitch
        prefs.edit()
            .putString(KEY_VOICE_GENDER, gender.name)
            .putFloat(KEY_SPEECH_PITCH, defaultPitch)
            .apply()
        applyCurrentConfiguration()
    }

    fun setSpeechRate(rate: Float) {
        speechRate = rate
        prefs.edit().putFloat(KEY_SPEECH_RATE, rate).apply()
        tts?.setSpeechRate(rate)
    }

    fun setSpeechPitch(pitch: Float) {
        speechPitch = pitch
        prefs.edit().putFloat(KEY_SPEECH_PITCH, pitch).apply()
        tts?.setPitch(pitch)
    }

    fun speak(text: String) {
        if (isInitialized && tts != null) {
            stop()
            applyCurrentConfiguration()
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "QUOTE_TTS_ID")
        }
    }

    fun testVoice() {
        val sampleText = when (currentLanguage) {
            AppLanguage.PORTUGUESE -> if (currentGender == VoiceGender.FEMALE) {
                "Olá! Esta é a voz feminina da inteligência artificial. Estou pronta para ler as suas cantadas e frases de psicologia."
            } else {
                "Olá! Esta é a voz masculina da inteligência artificial. Estou pronto para ler as suas cantadas e frases de psicologia."
            }
            AppLanguage.ENGLISH -> if (currentGender == VoiceGender.FEMALE) {
                "Hello! This is the AI female voice. I am ready to read quotes and psychology tips for you."
            } else {
                "Hello! This is the AI male voice. I am ready to read quotes and psychology tips for you."
            }
            AppLanguage.SPANISH -> if (currentGender == VoiceGender.FEMALE) {
                "¡Hola! Esta es la voz femenina de la inteligencia artificial. Lista para leer tus frases."
            } else {
                "¡Hola! Esta es la voz masculina de la inteligencia artificial. Listo para leer tus frases."
            }
        }
        speak(sampleText)
    }

    fun stop() {
        if (tts?.isSpeaking == true) {
            tts?.stop()
        }
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }

    companion object {
        private const val KEY_VOICE_GENDER = "pref_voice_gender"
        private const val KEY_LANGUAGE = "pref_app_language"
        private const val KEY_SPEECH_RATE = "pref_speech_rate"
        private const val KEY_SPEECH_PITCH = "pref_speech_pitch"
    }
}
