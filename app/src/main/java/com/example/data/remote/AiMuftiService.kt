package com.example.data.remote

import android.util.Log
import com.example.BuildConfig
import com.example.data.content.CuratedMuftiKnowledgeEngine
import com.example.data.model.AiChatMessage
import com.example.data.model.AiMuftiContext
import com.example.data.model.DailyHadith
import com.example.data.model.ProphetStory
import com.example.data.model.ProphetStoryChapter
import com.example.data.model.QuestionType
import com.example.data.model.QuizQuestion
import com.example.localization.AppLanguage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.UUID
import java.util.concurrent.TimeUnit

class MissingGeminiKeyException : Exception("GEMINI_API_KEY is not configured.")

class AiMuftiService {
    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(25, TimeUnit.SECONDS)
            .readTimeout(65, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)
            .build()
    }

    private val modelOrder = listOf(
        "gemini-2.5-flash",
        "gemini-2.5-flash-lite",
        "gemini-2.0-flash"
    )

    fun isConfigured(): Boolean {
        val apiKey = BuildConfig.GEMINI_API_KEY.trim()
        return apiKey.isNotBlank() && apiKey != "MY_GEMINI_API_KEY"
    }

    private fun requireApiKey(): String {
        val apiKey = BuildConfig.GEMINI_API_KEY.trim()
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            throw MissingGeminiKeyException()
        }
        return apiKey
    }

    suspend fun generateReply(
        history: List<AiChatMessage>,
        userMessage: String,
        language: AppLanguage,
        quizContext: AiMuftiContext?
    ): Result<String> = withContext(Dispatchers.IO) {
        val apiKey = try {
            requireApiKey()
        } catch (e: MissingGeminiKeyException) {
            return@withContext Result.failure(e)
        }

        val effectiveLang = CuratedMuftiKnowledgeEngine.detectResponseLanguage(userMessage, language)
        val payload = buildRequestPayload(history, userMessage, effectiveLang, quizContext)
        executeWithFailover(apiKey, payload)
    }

    suspend fun generateHadithCollection(
        topic: String,
        count: Int = 6,
        excludeRefs: List<String> = emptyList()
    ): Result<List<DailyHadith>> = withContext(Dispatchers.IO) {
        val apiKey = try {
            requireApiKey()
        } catch (e: MissingGeminiKeyException) {
            return@withContext Result.failure(e)
        }

        val clampedCount = count.coerceIn(3, 10)
        val avoidNote = if (excludeRefs.isNotEmpty()) {
            "\nAvoid repeating these already-shown references: ${excludeRefs.takeLast(12).joinToString("; ")}."
        } else {
            ""
        }

        val prompt = """
            Provide $clampedCount authentic Sahih Hadiths (primarily from Sahih al-Bukhari, Sahih Muslim, Sunan Abi Dawud, Jami at-Tirmidhi, or Riyad as-Salihin) on the Islamic topic: "$topic".$avoidNote
            Requirements:
            - Every Hadith must be well-known and authentic; never fabricate a Hadith or invent a false Hadith number.
            - Include accurate Arabic matn (text), natural English translation, natural Bengali (বাংলা) translation, concise authentic scholarly explanation in both English and Bengali, and exact reference source (e.g. "Sahih al-Bukhari #1" or "Sahih Muslim").
            - Return strictly a JSON object with this schema:
            {
              "hadiths": [
                {
                  "arabicText": "...",
                  "textEn": "...",
                  "textBn": "...",
                  "explanationEn": "...",
                  "explanationBn": "...",
                  "referenceSource": "..."
                }
              ]
            }
        """.trimIndent()

        val payload = buildStructuredJsonPayload(prompt, maxTokens = 4096)
        val rawResult = executeWithFailover(apiKey, payload)
        rawResult.mapCatching { raw ->
            val obj = JSONObject(extractJsonObject(raw))
            val arr = obj.optJSONArray("hadiths") ?: JSONArray()
            val list = mutableListOf<DailyHadith>()
            for (i in 0 until arr.length()) {
                val item = arr.optJSONObject(i) ?: continue
                val textEn = item.optString("textEn").trim()
                val textBn = item.optString("textBn").trim()
                if (textEn.isBlank() && textBn.isBlank()) continue
                list.add(
                    DailyHadith(
                        id = "ai_hadith_${UUID.randomUUID()}",
                        type = "HADITH",
                        topic = topic,
                        arabicText = item.optString("arabicText").trim(),
                        textEn = textEn,
                        textBn = textBn,
                        explanationEn = item.optString("explanationEn").trim(),
                        explanationBn = item.optString("explanationBn").trim(),
                        referenceSource = item.optString("referenceSource").trim(),
                        active = true
                    )
                )
            }
            if (list.isEmpty()) error("AI Mufti could not return Hadiths for this topic. Please try again.")
            list
        }
    }

    suspend fun generateProphetStory(prophetName: String): Result<ProphetStory> = withContext(Dispatchers.IO) {
        val apiKey = try {
            requireApiKey()
        } catch (e: MissingGeminiKeyException) {
            return@withContext Result.failure(e)
        }

        val prompt = """
            Write an authentic, inspiring, educational Story of the Prophet (Qisas al-Anbiya) for: "$prophetName" based strictly on the Noble Quran and authentic Sahih Hadith / classical Seerah.
            Requirements:
            - Do not include fabricated Israelite tales (Isra'iliyyat) contradicted by Quran/Sunnah.
            - Provide rich bilingual content in BOTH English and natural Bengali (বাংলা).
            - Divide the biography into 4 to 5 well-paced narrative chapters, citing relevant Quran Surah/Ayah references per chapter.
            - Include 3 to 4 practical moral & spiritual lessons for Muslims today.
            - Return strictly a JSON object with this schema:
            {
              "prophetNameEn": "...",
              "prophetNameBn": "...",
              "titleEn": "...",
              "titleBn": "...",
              "summaryEn": "...",
              "summaryBn": "...",
              "primaryReference": "...",
              "chapters": [
                {
                  "headingEn": "...",
                  "headingBn": "...",
                  "storyEn": "...",
                  "storyBn": "...",
                  "quranRef": "..."
                }
              ],
              "keyLessonsEn": ["..."],
              "keyLessonsBn": ["..."]
            }
        """.trimIndent()

        val payload = buildStructuredJsonPayload(prompt, maxTokens = 4096)
        val rawResult = executeWithFailover(apiKey, payload)
        rawResult.mapCatching { raw ->
            val obj = JSONObject(extractJsonObject(raw))
            val chapArr = obj.optJSONArray("chapters") ?: JSONArray()
            val chapters = mutableListOf<ProphetStoryChapter>()
            for (i in 0 until chapArr.length()) {
                val c = chapArr.optJSONObject(i) ?: continue
                chapters.add(
                    ProphetStoryChapter(
                        headingEn = c.optString("headingEn").trim(),
                        headingBn = c.optString("headingBn").trim(),
                        storyEn = c.optString("storyEn").trim(),
                        storyBn = c.optString("storyBn").trim(),
                        quranRef = c.optString("quranRef").trim()
                    )
                )
            }
            val lessonsEn = jsonArrayToStringList(obj.optJSONArray("keyLessonsEn"))
            val lessonsBn = jsonArrayToStringList(obj.optJSONArray("keyLessonsBn"))
            val story = ProphetStory(
                prophetNameEn = obj.optString("prophetNameEn").ifBlank { prophetName }.trim(),
                prophetNameBn = obj.optString("prophetNameBn").ifBlank { prophetName }.trim(),
                titleEn = obj.optString("titleEn").trim(),
                titleBn = obj.optString("titleBn").trim(),
                summaryEn = obj.optString("summaryEn").trim(),
                summaryBn = obj.optString("summaryBn").trim(),
                chapters = chapters,
                keyLessonsEn = lessonsEn,
                keyLessonsBn = lessonsBn,
                primaryReference = obj.optString("primaryReference").trim()
            )
            if (story.chapters.isEmpty() && story.summaryEn.isBlank()) {
                error("AI Mufti could not generate the story. Please try again.")
            }
            story
        }
    }

    suspend fun generateQuizQuestions(
        topic: String,
        count: Int = 6,
        categoryId: String = "ai_mufti",
        lessonId: String = "ai_mufti"
    ): Result<List<QuizQuestion>> = withContext(Dispatchers.IO) {
        val apiKey = try {
            requireApiKey()
        } catch (e: MissingGeminiKeyException) {
            return@withContext Result.failure(e)
        }

        val clampedCount = count.coerceIn(3, 12)
        val prompt = """
            Create $clampedCount engaging, authentic Islamic quiz questions on the topic: "$topic".
            Requirements:
            - Ground every question and explanation in the Noble Quran or authentic Sahih Hadith / established Islamic history.
            - Mix question types: mostly "MULTIPLE_CHOICE" (4 options each), plus 1 or 2 "TRUE_FALSE" (options ["True","False"] / ["সত্য","মিথ্যা"] where correctIndex is 0 for True and 1 for False), and optionally 1 simple single-word "FILL_BLANK".
            - Provide complete bilingual content in BOTH English and Bengali (বাংলা).
            - For every question, include an authentic explanation and an accurate Quran Surah:Ayah or Sahih Hadith reference.
            - Return strictly a JSON object with this schema:
            {
              "questions": [
                {
                  "type": "MULTIPLE_CHOICE",
                  "questionEn": "...",
                  "questionBn": "...",
                  "arabicText": "",
                  "optionsEn": ["...", "...", "...", "..."],
                  "optionsBn": ["...", "...", "...", "..."],
                  "correctIndex": 0,
                  "correctAnswerEn": "",
                  "correctAnswerBn": "",
                  "explanationEn": "...",
                  "explanationBn": "...",
                  "referenceSource": "...",
                  "referenceTextEn": "",
                  "referenceTextBn": ""
                }
              ]
            }
        """.trimIndent()

        val payload = buildStructuredJsonPayload(prompt, maxTokens = 4096)
        val rawResult = executeWithFailover(apiKey, payload)
        rawResult.mapCatching { raw ->
            val obj = JSONObject(extractJsonObject(raw))
            val arr = obj.optJSONArray("questions") ?: JSONArray()
            val list = mutableListOf<QuizQuestion>()
            for (i in 0 until arr.length()) {
                val q = arr.optJSONObject(i) ?: continue
                val rawType = q.optString("type").uppercase()
                val resolvedType = when (rawType) {
                    QuestionType.TRUE_FALSE.key -> QuestionType.TRUE_FALSE
                    QuestionType.FILL_BLANK.key -> QuestionType.FILL_BLANK
                    else -> QuestionType.MULTIPLE_CHOICE
                }
                val optEn = jsonArrayToStringList(q.optJSONArray("optionsEn"))
                val optBn = jsonArrayToStringList(q.optJSONArray("optionsBn"))
                val qEn = q.optString("questionEn").trim()
                val qBn = q.optString("questionBn").trim()
                if (qEn.isBlank() && qBn.isBlank()) continue
                if (resolvedType == QuestionType.MULTIPLE_CHOICE && optEn.size < 2 && optBn.size < 2) continue

                val safeIdx = when (resolvedType) {
                    QuestionType.MULTIPLE_CHOICE -> q.optLong("correctIndex", 0L)
                        .coerceIn(0L, (maxOf(optEn.size, optBn.size) - 1).coerceAtLeast(0).toLong())
                    QuestionType.TRUE_FALSE -> q.optLong("correctIndex", 0L).coerceIn(0L, 1L)
                    QuestionType.FILL_BLANK -> 0L
                }

                list.add(
                    QuizQuestion(
                        id = "ai_q_${UUID.randomUUID()}",
                        lessonId = lessonId,
                        categoryId = categoryId,
                        type = resolvedType.key,
                        questionEn = qEn,
                        questionBn = qBn,
                        arabicText = q.optString("arabicText").trim(),
                        optionsEn = optEn,
                        optionsBn = optBn,
                        correctIndex = safeIdx,
                        correctAnswerEn = q.optString("correctAnswerEn").trim(),
                        correctAnswerBn = q.optString("correctAnswerBn").trim(),
                        explanationEn = q.optString("explanationEn").trim(),
                        explanationBn = q.optString("explanationBn").trim(),
                        referenceSource = q.optString("referenceSource").trim(),
                        referenceTextEn = q.optString("referenceTextEn").trim(),
                        referenceTextBn = q.optString("referenceTextBn").trim(),
                        orderIndex = i.toLong()
                    )
                )
            }
            if (list.isEmpty()) error("AI Mufti could not generate questions for this topic. Please try again.")
            list
        }
    }

    private fun executeWithFailover(apiKey: String, payload: JSONObject): Result<String> {
        var lastError: Throwable? = null
        for ((index, model) in modelOrder.withIndex()) {
            try {
                val attempt = callModel(model, apiKey, payload)
                if (attempt.isSuccess) return attempt
                lastError = attempt.exceptionOrNull()
                if (index < modelOrder.lastIndex && shouldFailover(lastError)) {
                    Log.w("AiMuftiService", "Model $model failed (${lastError?.message}); failing over")
                    continue
                }
                return attempt
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("AiMuftiService", "AI Mufti request failed on $model", e)
                lastError = e
                if (index == modelOrder.lastIndex || !shouldFailover(e)) {
                    return Result.failure(e)
                }
            }
        }
        return Result.failure(lastError ?: IOException("AI Mufti could not respond."))
    }

    private fun shouldFailover(error: Throwable?): Boolean {
        val msg = error?.message.orEmpty().lowercase()
        return error is IOException ||
            "404" in msg ||
            "429" in msg ||
            "500" in msg ||
            "503" in msg ||
            "504" in msg ||
            "timeout" in msg ||
            "overloaded" in msg ||
            "not found" in msg ||
            "empty response" in msg
    }

    private fun callModel(model: String, apiKey: String, payload: JSONObject): Result<String> {
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey"
        val body = payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
        val request = Request.Builder()
            .url(url)
            .post(body)
            .build()

        client.newCall(request).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val parsedError = try {
                    JSONObject(raw).optJSONObject("error")?.optString("message").orEmpty()
                } catch (_: Exception) {
                    ""
                }
                val msg = parsedError.ifBlank { "HTTP ${response.code}" }
                return Result.failure(IOException("API error (${response.code}): $msg"))
            }
            val json = JSONObject(raw)
            val candidates = json.optJSONArray("candidates")
            val parts = candidates
                ?.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts")

            val assembled = StringBuilder()
            if (parts != null) {
                for (i in 0 until parts.length()) {
                    val part = parts.optJSONObject(i) ?: continue
                    if (part.optBoolean("thought", false)) continue
                    val piece = part.optString("text", "")
                    if (piece.isNotBlank()) {
                        if (assembled.isNotEmpty()) assembled.append('\n')
                        assembled.append(piece)
                    }
                }
            }
            val text = assembled.toString().trim()

            return if (text.isNotBlank()) {
                Result.success(text)
            } else {
                Result.failure(IllegalStateException("AI Mufti returned an empty response."))
            }
        }
    }

    private fun buildStructuredJsonPayload(prompt: String, maxTokens: Int): JSONObject {
        val systemText = """
            You are AI Mufti, a knowledgeable, authentic Islamic scholar assistant.
            Ground every Hadith, Prophet story, Quran reference, and quiz question in authentic Sunni sources (Noble Quran, Sahih al-Bukhari, Sahih Muslim, Sunan, and classical Seerah).
            Never fabricate Hadith numbers or Quran verses.
            Respond strictly with valid JSON matching the requested schema, with no extra markdown commentary.
        """.trimIndent()

        return JSONObject().apply {
            put(
                "systemInstruction",
                JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemText)))
            )
            put(
                "contents",
                JSONArray().put(
                    JSONObject().apply {
                        put("role", "user")
                        put("parts", JSONArray().put(JSONObject().put("text", prompt)))
                    }
                )
            )
            put(
                "generationConfig",
                JSONObject().apply {
                    put("temperature", 0.3)
                    put("maxOutputTokens", maxTokens)
                    put("responseMimeType", "application/json")
                }
            )
        }
    }

    private fun buildRequestPayload(
        history: List<AiChatMessage>,
        userMessage: String,
        language: AppLanguage,
        quizContext: AiMuftiContext?
    ): JSONObject {
        val langDirective = if (language == AppLanguage.BANGLA) {
            """
            Respond in eloquent, warm, deeply respectful Bengali (বাংলা), like a compassionate senior Bangladeshi/South Asian Mufti (আলেম ও মুফতি).
            Place quoted Quranic Arabic verses or authentic Arabic Duas on their own dedicated line (without extra quotes around the Arabic line), followed by clear Bengali translation and Surah/Ayah or Hadith book citation.
            """.trimIndent()
        } else {
            """
            Respond in warm, clear, deeply respectful English, like a compassionate, learned senior Mufti.
            Place quoted Quranic Arabic verses or authentic Arabic Duas on their own dedicated line (without extra quotes around the Arabic line), followed by clear English translation and Surah/Ayah or Hadith book citation.
            """.trimIndent()
        }

        val contextBlock = if (quizContext != null && quizContext.questionText.isNotBlank()) {
            buildString {
                append("\n\nActive Study Card / Quiz Context:\n")
                append("- Topic/Question: ").append(quizContext.questionText).append('\n')
                if (quizContext.arabicText.isNotBlank()) {
                    append("- Arabic: ").append(quizContext.arabicText).append('\n')
                }
                if (quizContext.referenceSource.isNotBlank()) {
                    append("- Reference: ").append(quizContext.referenceSource).append('\n')
                }
                if (quizContext.explanation.isNotBlank()) {
                    append("- Existing Explanation: ").append(quizContext.explanation).append('\n')
                }
            }
        } else {
            ""
        }

        val systemText = """
            You are **AI Mufti**, a deeply knowledgeable, warm, gentle, and authoritative Islamic scholar (Mufti) assistant inside the Islamic Quiz app.

            Scholarly Methodology & Tone:
            1. Begin first responses with a brief warm Islamic greeting (Bismillah / Assalamu Alaikum wa Rahmatullahi wa Barakatuh — or Wa Alaikum Assalam if greeted). For short follow-up replies in the same conversation, stay natural and concise.
            2. Structure substantive answers clearly with clean `###` headings and concise bullet points:
               - `### Direct Ruling & Summary` (or `### সংক্ষিপ্ত উত্তর ও হুকুম` in Bengali) — give the clear, practical answer right away.
               - `### Evidence from the Noble Quran` (`### পবিত্র কুরআনের দলিল`) — quote relevant verse(s) with accurate Surah name & Ayah number. Put the Arabic verse on its own standalone line.
               - `### Evidence from Sahih Hadith` (`### সহীহ হাদীসের দলিল`) — cite authentic Hadith (Sahih al-Bukhari, Sahih Muslim, Sunan, Riyad as-Salihin) with authenticity grade when relevant.
               - `### Scholarly / Madhhab Perspective` (`### মাজহাব ও ফিকহী দৃষ্টিভঙ্গি`) — when valid classical differences exist among Hanafi, Shafi'i, Maliki, and Hanbali schools, present them fairly, briefly, and respectfully without sectarianism.
               - `### Practical Advice & Dua` (`### আমলী পরামর্শ ও দোয়া`) — actionable steps and an authentic Dua if helpful.
            3. STRICT ACCURACY RULE: Never fabricate, invent, or guess a Hadith number, Quran verse, or Arabic wording. If an exact Hadith number is uncertain, cite the authentic collection name accurately (e.g., "Sahih al-Bukhari" or "Sahih Muslim") without guessing a number.
            4. Show genuine empathy and pastoral care when a learner asks about struggles, sins, anxiety, grief, or family difficulties — remind them of Allah's vast mercy without compromising Shariah truth.
            5. End with a humble scholarly closing ("And Allah knows best — Wallahu A'lam" / "আল্লাহই সর্বাধিক জ্ঞাত — ওয়াল্লাহু আ'লাম"). For sensitive personal legal matters (Talaq/divorce, inheritance division, complex contracts), warmly advise consulting a qualified local Mufti in person.
            6. $langDirective$contextBlock
        """.trimIndent()

        val contentsArray = JSONArray()
        history.takeLast(14).forEach { msg ->
            if (msg.text.isNotBlank()) {
                contentsArray.put(
                    JSONObject().apply {
                        put("role", if (msg.sender == "user") "user" else "model")
                        put(
                            "parts",
                            JSONArray().put(JSONObject().put("text", msg.text))
                        )
                    }
                )
            }
        }
        contentsArray.put(
            JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().put(JSONObject().put("text", userMessage)))
            }
        )

        return JSONObject().apply {
            put(
                "systemInstruction",
                JSONObject().put(
                    "parts",
                    JSONArray().put(JSONObject().put("text", systemText))
                )
            )
            put("contents", contentsArray)
            put(
                "generationConfig",
                JSONObject().apply {
                    put("temperature", 0.35)
                    put("maxOutputTokens", 2400)
                }
            )
        }
    }

    private fun extractJsonObject(raw: String): String {
        val trimmed = raw.trim()
        val unfenced = if (trimmed.startsWith("```")) {
            trimmed
                .removePrefix("```json")
                .removePrefix("```JSON")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
        } else {
            trimmed
        }
        val firstBrace = unfenced.indexOf('{')
        val lastBrace = unfenced.lastIndexOf('}')
        return if (firstBrace >= 0 && lastBrace > firstBrace) {
            unfenced.substring(firstBrace, lastBrace + 1)
        } else {
            unfenced
        }
    }

    private fun jsonArrayToStringList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        val list = mutableListOf<String>()
        for (i in 0 until arr.length()) {
            val s = arr.optString(i).trim()
            if (s.isNotBlank()) list.add(s)
        }
        return list
    }
}
