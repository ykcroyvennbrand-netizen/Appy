package com.example.voice

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.localization.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale

enum class MuftiPlaybackStatus {
    IDLE,
    PREPARING,
    SPEAKING,
    PAUSED,
    UNAVAILABLE,
    ERROR
}

data class MuftiVoiceState(
    val status: MuftiPlaybackStatus = MuftiPlaybackStatus.IDLE,
    val activeItemId: String? = null,
    val activeTitle: String = "",
    val speechRate: Float = 1.0f,
    val currentChunkIndex: Int = 0,
    val totalChunks: Int = 0,
    val isBanglaSpeech: Boolean = false,
    val statusMessage: String? = null
) {
    val isSpeakingOrPaused: Boolean
        get() = status == MuftiPlaybackStatus.SPEAKING ||
            status == MuftiPlaybackStatus.PAUSED ||
            status == MuftiPlaybackStatus.PREPARING
}

object MuftiSpeechPreprocessor {

    fun cleanForSpeech(rawText: String): String {
        if (rawText.isBlank()) return ""
        return rawText
            .replace(Regex("```[\\s\\S]*?```"), " ")
            .replace(Regex("`([^`]*)`"), "$1")
            .replace(Regex("^#{1,6}\\s*", RegexOption.MULTILINE), "")
            .replace("**", "")
            .replace("__", "")
            .replace("•", ", ")
            .replace("ﷺ", " sallallahu alayhi wa sallam ")
            .replace(Regex("^[\\-*]\\s+", RegexOption.MULTILINE), "")
            .replace(Regex("\\[(.*?)\\]\\(.*?\\)"), "$1")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    fun splitIntoChunks(cleanText: String, maxChunkChars: Int = 220): List<String> {
        val text = cleanText.trim()
        if (text.isBlank()) return emptyList()
        val limit = maxChunkChars.coerceAtLeast(60)
        val rawSentences = text.split(Regex("(?<=[.?!।\\n])\\s+"))
        val chunks = ArrayList<String>()
        val buffer = StringBuilder()

        fun flushBuffer() {
            if (buffer.isNotBlank()) {
                chunks.add(buffer.toString().trim())
                buffer.setLength(0)
            }
        }

        for (sentenceRaw in rawSentences) {
            val sentence = sentenceRaw.trim()
            if (sentence.isBlank()) continue

            if (sentence.length <= limit) {
                if (buffer.isEmpty()) {
                    buffer.append(sentence)
                } else if (buffer.length + 1 + sentence.length <= limit) {
                    buffer.append(' ').append(sentence)
                } else {
                    flushBuffer()
                    buffer.append(sentence)
                }
            } else {
                flushBuffer()
                // Split long sentences cleanly along word boundaries
                val words = sentence.split(Regex("\\s+"))
                for (word in words) {
                    if (buffer.isEmpty()) {
                        buffer.append(word)
                    } else if (buffer.length + 1 + word.length <= limit) {
                        buffer.append(' ').append(word)
                    } else {
                        flushBuffer()
                        buffer.append(word)
                    }
                }
                flushBuffer()
            }
        }
        flushBuffer()
        return chunks
    }

    fun containsBanglaScript(text: String): Boolean =
        text.any { ch -> ch in '\u0980'..'\u09FF' }

    fun resolveSpeechLanguage(text: String, appLanguage: AppLanguage): AppLanguage =
        when {
            containsBanglaScript(text) -> AppLanguage.BANGLA
            appLanguage == AppLanguage.BANGLA -> AppLanguage.ENGLISH
            else -> AppLanguage.ENGLISH
        }
}

class MuftiVoiceController(
    context: Context
) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())

    private val _state = MutableStateFlow(MuftiVoiceState())
    val state: StateFlow<MuftiVoiceState> = _state.asStateFlow()

    private var tts: TextToSpeech? = null
    private var isEngineReady = false
    private var engineFailed = false
    private var isReleased = false

    private var queuedChunks: List<String> = emptyList()
    private var chunkIndex: Int = 0
    private var pendingSpeakAfterInit: Triple<String, String, AppLanguage>? = null
    private var currentSpeechIsBangla: Boolean = false
    private var currentSpeechTitle: String = ""
    private var currentSpeechId: String = ""
    private var fallbackNoticeBangla: String = ""
    private var fallbackNoticeUnavailable: String = ""

    private fun ensureInitialized() {
        if (isReleased || tts != null || engineFailed) return
        runCatching {
            tts = TextToSpeech(appContext) { status ->
                mainHandler.post {
                    if (isReleased) {
                        releaseInternal()
                        return@post
                    }
                    if (status == TextToSpeech.SUCCESS) {
                        isEngineReady = true
                        attachProgressListener()
                        val pending = pendingSpeakAfterInit
                        pendingSpeakAfterInit = null
                        if (pending != null) {
                            startSpeakingChunks(pending.first, pending.second, pending.third)
                        }
                    } else {
                        engineFailed = true
                        pendingSpeakAfterInit = null
                        _state.update {
                            it.copy(
                                status = MuftiPlaybackStatus.UNAVAILABLE,
                                statusMessage = fallbackNoticeUnavailable.ifBlank {
                                    "Voice playback is unavailable on this device."
                                }
                            )
                        }
                    }
                }
            }
        }.onFailure { err ->
            Log.w("MuftiVoiceController", "TextToSpeech init failed safely", err)
            engineFailed = true
            _state.update {
                it.copy(
                    status = MuftiPlaybackStatus.UNAVAILABLE,
                    statusMessage = fallbackNoticeUnavailable.ifBlank {
                        "Voice playback is unavailable on this device."
                    }
                )
            }
        }
    }

    private fun attachProgressListener() {
        runCatching {
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    // Handled via chunk advancement
                }

                override fun onDone(utteranceId: String?) {
                    mainHandler.post {
                        if (isReleased) return@post
                        val expectedId = "${currentSpeechId}_$chunkIndex"
                        if (utteranceId == expectedId && _state.value.status == MuftiPlaybackStatus.SPEAKING) {
                            chunkIndex++
                            if (chunkIndex < queuedChunks.size) {
                                speakCurrentChunk()
                            } else {
                                stopInternal(keepStatusMessage = false)
                            }
                        }
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    mainHandler.post {
                        if (isReleased) return@post
                        _state.update {
                            it.copy(
                                status = MuftiPlaybackStatus.ERROR,
                                statusMessage = fallbackNoticeUnavailable.ifBlank {
                                    "Voice playback paused safely."
                                }
                            )
                        }
                    }
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    mainHandler.post {
                        if (isReleased) return@post
                        _state.update {
                            it.copy(
                                status = MuftiPlaybackStatus.ERROR,
                                statusMessage = fallbackNoticeUnavailable.ifBlank {
                                    "Voice playback encountered a device audio error."
                                }
                            )
                        }
                    }
                }
            })
        }
    }

    fun speak(
        itemId: String,
        title: String,
        rawText: String,
        appLanguage: AppLanguage,
        banglaVoiceUnavailableHint: String,
        ttsUnavailableHint: String
    ) {
        if (isReleased) return
        fallbackNoticeBangla = banglaVoiceUnavailableHint
        fallbackNoticeUnavailable = ttsUnavailableHint

        val current = _state.value
        if (current.activeItemId == itemId && current.status == MuftiPlaybackStatus.SPEAKING) {
            pause()
            return
        }
        if (current.activeItemId == itemId && current.status == MuftiPlaybackStatus.PAUSED) {
            resume()
            return
        }

        val cleaned = MuftiSpeechPreprocessor.cleanForSpeech(rawText)
        if (cleaned.isBlank()) return

        stopEngineOnly()
        currentSpeechId = itemId
        currentSpeechTitle = title
        _state.update {
            it.copy(
                status = MuftiPlaybackStatus.PREPARING,
                activeItemId = itemId,
                activeTitle = title,
                currentChunkIndex = 0,
                totalChunks = 0,
                statusMessage = null
            )
        }

        if (engineFailed) {
            _state.update {
                it.copy(
                    status = MuftiPlaybackStatus.UNAVAILABLE,
                    statusMessage = ttsUnavailableHint
                )
            }
            return
        }

        if (!isEngineReady) {
            pendingSpeakAfterInit = Triple(itemId, title, appLanguage)
            queuedChunks = MuftiSpeechPreprocessor.splitIntoChunks(cleaned)
            currentSpeechIsBangla = MuftiSpeechPreprocessor.containsBanglaScript(cleaned)
            ensureInitialized()
        } else {
            queuedChunks = MuftiSpeechPreprocessor.splitIntoChunks(cleaned)
            currentSpeechIsBangla = MuftiSpeechPreprocessor.containsBanglaScript(cleaned)
            startSpeakingChunks(itemId, title, appLanguage)
        }
    }

    private fun startSpeakingChunks(itemId: String, title: String, appLanguage: AppLanguage) {
        val engine = tts
        if (engine == null || !isEngineReady || queuedChunks.isEmpty()) {
            _state.update {
                it.copy(
                    status = MuftiPlaybackStatus.UNAVAILABLE,
                    statusMessage = fallbackNoticeUnavailable
                )
            }
            return
        }

        val wantBangla = currentSpeechIsBangla || appLanguage == AppLanguage.BANGLA
        var statusNote: String? = null

        val langAvailable = runCatching {
            if (wantBangla) {
                val bdResult = engine.setLanguage(Locale.forLanguageTag("bn-BD"))
                if (bdResult == TextToSpeech.LANG_MISSING_DATA || bdResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    val inResult = engine.setLanguage(Locale.forLanguageTag("bn-IN"))
                    if (inResult == TextToSpeech.LANG_MISSING_DATA || inResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                        engine.setLanguage(Locale.US)
                        statusNote = fallbackNoticeBangla
                        false
                    } else {
                        true
                    }
                } else {
                    true
                }
            } else {
                val usResult = engine.setLanguage(Locale.US)
                usResult != TextToSpeech.LANG_MISSING_DATA && usResult != TextToSpeech.LANG_NOT_SUPPORTED
            }
        }.getOrElse {
            statusNote = fallbackNoticeUnavailable
            false
        }

        if (!langAvailable && wantBangla && currentSpeechIsBangla) {
            // Pure Bangla text without a Bangla TTS voice installed cannot speak Bangla legibly
            _state.update {
                it.copy(
                    status = MuftiPlaybackStatus.UNAVAILABLE,
                    activeItemId = itemId,
                    activeTitle = title,
                    isBanglaSpeech = true,
                    statusMessage = statusNote ?: fallbackNoticeBangla
                )
            }
            return
        }

        chunkIndex = 0
        _state.update {
            it.copy(
                status = MuftiPlaybackStatus.SPEAKING,
                activeItemId = itemId,
                activeTitle = title,
                currentChunkIndex = 0,
                totalChunks = queuedChunks.size,
                isBanglaSpeech = wantBangla,
                statusMessage = statusNote
            )
        }
        speakCurrentChunk()
    }

    private fun speakCurrentChunk() {
        val engine = tts ?: return
        val chunk = queuedChunks.getOrNull(chunkIndex) ?: run {
            stopInternal(keepStatusMessage = false)
            return
        }
        val utteranceId = "${currentSpeechId}_$chunkIndex"
        _state.update {
            it.copy(
                status = MuftiPlaybackStatus.SPEAKING,
                currentChunkIndex = chunkIndex + 1,
                totalChunks = queuedChunks.size
            )
        }
        val result = runCatching {
            engine.setSpeechRate(_state.value.speechRate)
            engine.speak(chunk, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        }.getOrDefault(TextToSpeech.ERROR)

        if (result == TextToSpeech.ERROR) {
            _state.update {
                it.copy(
                    status = MuftiPlaybackStatus.ERROR,
                    statusMessage = fallbackNoticeUnavailable.ifBlank {
                        "Unable to start audio playback."
                    }
                )
            }
        }
    }

    fun pause() {
        if (_state.value.status != MuftiPlaybackStatus.SPEAKING) return
        stopEngineOnly()
        _state.update { it.copy(status = MuftiPlaybackStatus.PAUSED) }
    }

    fun resume() {
        if (_state.value.status != MuftiPlaybackStatus.PAUSED) return
        if (queuedChunks.isEmpty() || chunkIndex >= queuedChunks.size) {
            stopInternal(keepStatusMessage = false)
            return
        }
        speakCurrentChunk()
    }

    fun stop() {
        stopInternal(keepStatusMessage = false)
    }

    fun dismissStatusMessage() {
        _state.update {
            if (it.status == MuftiPlaybackStatus.UNAVAILABLE || it.status == MuftiPlaybackStatus.ERROR) {
                MuftiVoiceState(speechRate = it.speechRate)
            } else {
                it.copy(statusMessage = null)
            }
        }
    }

    fun cycleSpeechRate() {
        val next = when {
            _state.value.speechRate < 0.95f -> 1.0f
            _state.value.speechRate < 1.1f -> 1.15f
            else -> 0.85f
        }
        _state.update { it.copy(speechRate = next) }
        if (_state.value.status == MuftiPlaybackStatus.SPEAKING) {
            stopEngineOnly()
            speakCurrentChunk()
        }
    }

    fun pauseIfActive() {
        if (_state.value.status == MuftiPlaybackStatus.SPEAKING) {
            pause()
        }
    }

    fun release() {
        isReleased = true
        mainHandler.removeCallbacksAndMessages(null)
        releaseInternal()
    }

    private fun stopEngineOnly() {
        runCatching { tts?.stop() }
    }

    private fun stopInternal(keepStatusMessage: Boolean) {
        stopEngineOnly()
        queuedChunks = emptyList()
        chunkIndex = 0
        pendingSpeakAfterInit = null
        _state.update { prev ->
            MuftiVoiceState(
                status = MuftiPlaybackStatus.IDLE,
                speechRate = prev.speechRate,
                statusMessage = if (keepStatusMessage) prev.statusMessage else null
            )
        }
    }

    private fun releaseInternal() {
        stopEngineOnly()
        runCatching { tts?.shutdown() }
        tts = null
        isEngineReady = false
    }
}
