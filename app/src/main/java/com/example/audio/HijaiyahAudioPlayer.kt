package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import android.util.Log
import com.example.model.HijaiyahLetter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

class HijaiyahAudioPlayer(context: Context) {
    private var tts: TextToSpeech? = null
    private var isReady = false
    private var isArabicSupported = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isReady = true
                val arLocale = Locale.forLanguageTag("ar-SA")
                val res = tts?.setLanguage(arLocale)
                isArabicSupported = res != TextToSpeech.LANG_MISSING_DATA &&
                    res != TextToSpeech.LANG_NOT_SUPPORTED
                if (!isArabicSupported) {
                    tts?.setLanguage(Locale.forLanguageTag("id-ID"))
                }
                tts?.setSpeechRate(0.75f)
            } else {
                Log.w("HijaiyahAudio", "TextToSpeech init failed with status $status")
            }
        }
    }

    fun speakLetter(letter: HijaiyahLetter): Boolean {
        if (isReady && tts != null) {
            val textToSpeak = if (isArabicSupported) letter.speakTextAr else letter.phonetic
            val result = tts?.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, "hijaiyah_${letter.id}")
            if (result == TextToSpeech.SUCCESS) {
                return true
            }
        }
        playSoftAcousticTone()
        return false
    }

    private fun playSoftAcousticTone() {
        Thread {
            try {
                val sampleRate = 22050
                val durationSamples = (sampleRate * 0.22).toInt()
                val buffer = ShortArray(durationSamples)
                for (i in 0 until durationSamples) {
                    val env = 1.0 - (i.toDouble() / durationSamples)
                    val sample = sin(2.0 * PI * 523.25 * i / sampleRate) * 0.35 * env
                    buffer[i] = (sample * Short.MAX_VALUE).toInt().toShort()
                }
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(buffer, 0, buffer.size)
                track.play()
                Thread.sleep(260)
                track.release()
            } catch (e: Exception) {
                Log.w("HijaiyahAudio", "Fallback chime skipped: ${e.message}")
            }
        }.start()
    }

    fun release() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
