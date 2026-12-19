package com.example.data.content

import com.example.data.model.AiMuftiContext
import com.example.data.model.DailyHadith
import com.example.data.model.ProphetStory
import com.example.localization.AppLanguage

data class MuftiFallbackResponse(
    val replyText: String,
    val followUpSuggestions: List<String>
)

object CuratedMuftiKnowledgeEngine {

    private val greetingTokens = setOf(
        "salam", "salaam", "assalamu", "assalam", "as-salamu", "hello", "hi", "hey",
        "সালাম", "আসসালামু", "হ্যালো", "হাই"
    )

    fun detectResponseLanguage(userMessage: String, appLanguage: AppLanguage): AppLanguage {
        val hasBengaliScript = userMessage.any { ch -> ch in '\u0980'..'\u09FF' }
        if (hasBengaliScript) return AppLanguage.BANGLA
        val lower = userMessage.lowercase()
        val banglishMarkers = listOf("kivabe", "kibhabe", "ki bhabe", "korbo", "namaj", "roja", "oju", "gosol", "gunah", "bolun", "janan")
        if (banglishMarkers.any { lower.contains(it) }) return AppLanguage.BANGLA
        return appLanguage
    }

    fun generateAnswer(
        userMessage: String,
        appLanguage: AppLanguage,
        quizContext: AiMuftiContext?,
        extraHadiths: List<DailyHadith> = emptyList(),
        extraStories: List<ProphetStory> = emptyList()
    ): MuftiFallbackResponse {
        val lang = detectResponseLanguage(userMessage, appLanguage)
        val clean = userMessage.trim()
        val lower = clean.lowercase()

        // 1. Greeting-only message
        val words = lower.split(Regex("[\\s,!.?؟]+")).filter { it.isNotBlank() }
        if (words.isNotEmpty() && words.size <= 5 && words.any { it in greetingTokens } && quizContext == null) {
            return buildGreetingReply(lang)
        }

        // 2. Active Quiz / Hadith / Bookmark context attached
        if (quizContext != null && quizContext.questionText.isNotBlank()) {
            return buildContextAwareReply(clean, quizContext, lang)
        }

        // 3. Direct Prophet Story match (check both Firestore admin stories and built-in library)
        val allStories = (extraStories + IslamicKnowledgeLibrary.getAllProphetStories())
            .distinctBy { it.prophetNameEn.trim().lowercase() }
        val matchedStory = findMatchingStory(lower, allStories)
        if (matchedStory != null && (lower.contains("story") || lower.contains("prophet") || lower.contains("nabi") ||
                lower.contains("life") || lower.contains("seerah") || lower.contains("কাহিনী") ||
                lower.contains("জীবনী") || lower.contains("নবী") || lower.contains("রাসূল") || words.size <= 4)
        ) {
            return buildProphetStoryReply(matchedStory, lang)
        }

        // 4. Weighted match across curated scholarly Mufti topics
        val bestTopic = scoreBestTopic(lower)
        if (bestTopic != null) {
            return MuftiFallbackResponse(
                replyText = if (lang == AppLanguage.BANGLA) bestTopic.answerBn else bestTopic.answerEn,
                followUpSuggestions = if (lang == AppLanguage.BANGLA) bestTopic.followUpsBn else bestTopic.followUpsEn
            )
        }

        // 5. Search across all Hadiths (Admin Firestore + Curated library) and Quiz Q&As
        val allHadiths = (extraHadiths + IslamicKnowledgeLibrary.getAllDailyHadiths())
            .distinctBy { "${it.referenceSource}|${it.textEn.take(40)}".lowercase() }
        val matchingHadiths = findMatchingHadiths(lower, allHadiths)
        if (matchingHadiths.isNotEmpty()) {
            return buildHadithBasedReply(clean, matchingHadiths.take(2), lang)
        }

        val matchingQuestions = findMatchingQuizItems(lower)
        if (matchingQuestions.isNotEmpty()) {
            val q = matchingQuestions.first()
            return buildQuizKnowledgeReply(q.localizedQuestion(lang), q.arabicText, q.localizedExplanation(lang), q.referenceSource, lang)
        }

        // 6. If a Prophet name appeared anywhere in a longer question
        if (matchedStory != null) {
            return buildProphetStoryReply(matchedStory, lang)
        }

        // 7. Respectful general scholarly guidance with helpful next topics
        return buildGeneralGuidanceReply(clean, lang)
    }

    fun suggestFollowUps(userMessage: String, replyText: String, appLanguage: AppLanguage): List<String> {
        val lang = detectResponseLanguage(userMessage, appLanguage)
        val combined = "$userMessage $replyText".lowercase()
        val matched = scoreBestTopic(combined)
        if (matched != null) {
            return if (lang == AppLanguage.BANGLA) matched.followUpsBn else matched.followUpsEn
        }
        return if (lang == AppLanguage.BANGLA) {
            listOf(
                "নামাজে মনোযোগ বাড়ানোর উপায় কী?",
                "খাঁটি তাওবা করার নিয়ম কী?",
                "দুশ্চিন্তা দূর করার সহীহ দোয়া কী?"
            )
        } else {
            listOf(
                "How do I increase Khushu in Salah?",
                "What are the conditions of sincere Tawbah?",
                "What are the best Duas for peace of heart?"
            )
        }
    }

    private fun scoreBestTopic(queryLower: String): MuftiTopicEntry? {
        var best: MuftiTopicEntry? = null
        var bestScore = 0
        for (topic in CuratedMuftiTopics.all) {
            var score = 0
            for (kw in topic.keywords) {
                if (queryLower.contains(kw)) {
                    score += if (kw.contains(' ')) 4 else if (kw.length >= 5) 3 else 2
                }
            }
            if (score > bestScore) {
                bestScore = score
                best = topic
            }
        }
        return if (bestScore >= 2) best else null
    }

    private fun findMatchingStory(queryLower: String, stories: List<ProphetStory>): ProphetStory? {
        return stories.firstOrNull { story ->
            val shortEn = story.prophetNameEn.lowercase()
                .removePrefix("prophet ")
                .substringBefore(" (")
                .substringBefore(" ﷺ")
                .trim()
            val shortBn = story.prophetNameBn.lowercase()
                .removePrefix("হযরত ")
                .removePrefix("নবী ")
                .substringBefore(" (")
                .substringBefore(" ﷺ")
                .trim()
            (shortEn.length >= 3 && queryLower.contains(shortEn)) ||
                (shortBn.length >= 2 && queryLower.contains(shortBn))
        }
    }

    private fun findMatchingHadiths(queryLower: String, hadiths: List<DailyHadith>): List<DailyHadith> {
        val tokens = queryLower.split(Regex("[\\s,!.?؟]+"))
            .filter { it.length >= 3 && it !in stopWords }
        if (tokens.isEmpty()) return emptyList()
        return hadiths
            .map { h ->
                val hay = "${h.topic} ${h.textEn} ${h.textBn} ${h.explanationEn} ${h.explanationBn} ${h.referenceSource}".lowercase()
                val hits = tokens.count { hay.contains(it) }
                h to hits
            }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .map { it.first }
    }

    private fun findMatchingQuizItems(queryLower: String) =
        IslamicKnowledgeLibrary.getAllQuizQuestions()
            .map { q ->
                val tokens = queryLower.split(Regex("[\\s,!.?؟]+")).filter { it.length >= 3 && it !in stopWords }
                val hay = "${q.questionEn} ${q.questionBn} ${q.explanationEn} ${q.explanationBn} ${q.referenceSource}".lowercase()
                q to tokens.count { hay.contains(it) }
            }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .map { it.first }

    private fun buildGreetingReply(lang: AppLanguage): MuftiFallbackResponse {
        return if (lang == AppLanguage.BANGLA) {
            MuftiFallbackResponse(
                replyText = """
ওয়া আলাইকুমুস সালাম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহ!

আলহামদুলিল্লাহ, আপনাকে স্বাগতম। আমি আপনার **ইসলামিক মুফতি সহায়ক** — পবিত্র কুরআন, সহীহ হাদীস এবং স্বীকৃত আহলে সুন্নাহর ফিকহের আলোকে আপনাকে স্পষ্ট, প্রামাণিক ও আন্তরিক দিকনির্দেশনা দিতে প্রস্তুত।

### আপনি কী বিষয়ে জানতে চান?
- **ইবাদত ও ফিকহ**: ওযু, ফরজ গোসল, নামাজ, কাজা নামাজ, রোজা, যাকাত, হজ ও উমরাহ
- **দোয়া ও আত্মিক প্রশান্তি**: দুশ্চিন্তা থেকে মুক্তি, খাঁটি তাওবা, ইস্তিখারা ও সকাল-সন্ধ্যার জিকির
- **পরিবার ও আখলাক**: পিতামাতার হক, বিবাহ, হালাল-হারাম, সুদ বর্জন ও উত্তম চরিত্র
- **কুরআন ও নবীদের জীবনী**: সূরার ফজিলত, সহীহ হাদীস এবং নবী-রাসূলগণের কাহিনী

নিচে আপনার প্রশ্নটি লিখুন, ইনশাআল্লাহ কুরআন-হাদীসের দলিলসহ উত্তর পাবেন।
                """.trimIndent(),
                followUpSuggestions = listOf(
                    "নামাজের ফরজ ও মনোযোগ বাড়ানোর উপায় কী?",
                    "দুশ্চিন্তা দূর করার সহীহ দোয়া কী?",
                    "যাকাত কীভাবে হিসাব করতে হয়?"
                )
            )
        } else {
            MuftiFallbackResponse(
                replyText = """
Wa Alaikum Assalam wa Rahmatullahi wa Barakatuh!

Alhamdulillah, welcome! I am your **Islamic Mufti Assistant** — here to help you with clear, compassionate, and well-referenced guidance grounded in the Noble Quran, Sahih Hadith, and recognized Sunni Fiqh.

### How May I Assist You Today?
- **Worship & Fiqh**: Wudu, Ghusl, 5 Daily Prayers, Qada prayers, Fasting & Ramadan, Zakat, Hajj & Umrah
- **Duas & Heart Peace**: Relief from anxiety, sincere Tawbah, Salat al-Istikhara, Morning & Evening Adhkar
- **Family & Character**: Rights of parents, Nikah & marriage, Halal & Riba, anger management, and Akhlaq
- **Quran & Prophets**: Virtues of Surahs, authentic Hadiths, and Stories of the Prophets (Qisas al-Anbiya)

Type any question below — InshaAllah I will walk you through the ruling, Quran & Hadith evidence, and practical steps.
                """.trimIndent(),
                followUpSuggestions = listOf(
                    "How do I perform Wudu and Salah properly?",
                    "What are authentic Duas for anxiety and stress?",
                    "How do I calculate Zakat accurately?"
                )
            )
        }
    }

    private fun buildContextAwareReply(
        userQuestion: String,
        ctx: AiMuftiContext,
        lang: AppLanguage
    ): MuftiFallbackResponse {
        val arabicBlock = if (ctx.arabicText.isNotBlank()) "\n${ctx.arabicText}\n" else ""
        val refLine = ctx.referenceSource.ifBlank { if (lang == AppLanguage.BANGLA) "কুরআন ও সহীহ সুন্নাহ" else "Noble Quran & Sahih Sunnah" }

        return if (lang == AppLanguage.BANGLA) {
            MuftiFallbackResponse(
                replyText = """
বিসমিল্লাহির রাহমানির রাহীম। আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহ।

### প্রসঙ্গভিত্তিক প্রামাণিক ব্যাখ্যা
আপনি যে বিষয়টি নিয়ে জানতে চেয়েছেন: **"${ctx.questionText}"**$arabicBlock
### মূল শিক্ষা ও বিশ্লেষণ
${ctx.explanation.ifBlank { "এই পাঠটি পবিত্র কুরআন ও সহীহ সুন্নাহর মৌলিক শিক্ষার ওপর প্রতিষ্ঠিত।" }}

### তথ্যসূত্র
- **$refLine**

### আমলী দিকনির্দেশনা
- এই শিক্ষাটি দৈনন্দিন জীবনে প্রয়োগ করুন এবং নিয়মিত রিভিশনের জন্য আপনার **জ্ঞান ভল্টে** সংরক্ষণ করে রাখুন।
- যদি আপনার প্রশ্নটি ("$userQuestion") এর কোনো নির্দিষ্ট ফিকহী শাখা বা ব্যক্তিগত পরিস্থিতির সাথে সম্পর্কিত হয়, তবে সরাসরি সেই বিষয়টি বিস্তারিত লিখে জিজ্ঞাসা করুন।

আল্লাহই সর্বাধিক জ্ঞাত — **ওয়াল্লাহু আ'লাম (والله أعلم)**।
                """.trimIndent(),
                followUpSuggestions = listOf(
                    "এই বিষয়টির সাথে সম্পর্কিত আরও সহীহ হাদীস বলুন",
                    "দৈনন্দিন জীবনে এর ওপর কীভাবে আমল করব?",
                    "নামাজ ও ইবাদতের ফরজগুলো কী কী?"
                )
            )
        } else {
            MuftiFallbackResponse(
                replyText = """
Bismillahir Rahmanir Rahim. Assalamu Alaikum wa Rahmatullahi wa Barakatuh.

### Scholarly Breakdown of Your Selected Study Card
Regarding: **"${ctx.questionText}"**$arabicBlock
### Authentic Explanation
${ctx.explanation.ifBlank { "This lesson is grounded in the authentic guidance of the Noble Quran and Prophetic Sunnah." }}

### Primary Reference
- **$refLine**

### Practical Reflection
- Reflect on how to apply this teaching directly in your worship, speech, and family life today.
- Save it in your **Knowledge Vault** for regular revision, and feel free to ask a follow-up question about any specific Fiqh ruling or Dua connected to it!

And Allah knows best — **Wallahu A'lam (والله أعلم)**.
                """.trimIndent(),
                followUpSuggestions = listOf(
                    "Share related Sahih Hadiths on this topic",
                    "How do I apply this in daily life?",
                    "Teach me an authentic Dua related to this"
                )
            )
        }
    }

    private fun buildProphetStoryReply(story: ProphetStory, lang: AppLanguage): MuftiFallbackResponse {
        val chaptersPreview = story.chapters.take(3).joinToString("\n\n") { ch ->
            val ref = if (ch.quranRef.isNotBlank()) " *(${ch.quranRef})*" else ""
            "- **${ch.localizedHeading(lang)}**$ref: ${ch.localizedStory(lang)}"
        }
        val lessonsBlock = story.localizedLessons(lang).joinToString("\n") { "- $it" }

        return if (lang == AppLanguage.BANGLA) {
            MuftiFallbackResponse(
                replyText = """
বিসমিল্লাহির রাহমানির রাহীম। আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহ।

### ${story.localizedName(lang)} — ${story.localizedTitle(lang)}
${story.localizedSummary(lang)}

### কুরআন ও সহীহ সূত্রভিত্তিক মূল ঘটনাপ্রবাহ
$chaptersPreview

### আমাদের জীবনের জন্য শিক্ষা
$lessonsBlock

### তথ্যসূত্র
- **${story.primaryReference.ifBlank { "পবিত্র কুরআন ও সহীহ সুন্নাহ" }}**
- সম্পূর্ণ অধ্যায়ভিত্তিক জীবনী পড়তে ও কুইজ দিতে ওপরের **"নবীদের কাহিনী"** ট্যাবেও দেখতে পারেন।

আল্লাহই সর্বাধিক জ্ঞাত — **ওয়াল্লাহু আ'লাম (والله أعلم)**।
                """.trimIndent(),
                followUpSuggestions = listOf(
                    "হযরত মুহাম্মাদ ﷺ-এর সীরাত সম্পর্কে বলুন",
                    "হযরত ইবরাহীম (আ.)-এর কাহিনী বলুন",
                    "হযরত ইউসুফ (আ.) থেকে আমরা কী শিখি?"
                )
            )
        } else {
            MuftiFallbackResponse(
                replyText = """
Bismillahir Rahmanir Rahim. Assalamu Alaikum wa Rahmatullahi wa Barakatuh.

### ${story.localizedName(lang)} — ${story.localizedTitle(lang)}
${story.localizedSummary(lang)}

### Key Chapters from the Quran & Authentic Tradition
$chaptersPreview

### Timeless Lessons for Us Today
$lessonsBlock

### Primary Reference
- **${story.primaryReference.ifBlank { "Noble Quran & Classical Seerah" }}**
- You can also read every chapter and take a quiz on this Prophet inside the **Nabi Stories** tab above!

And Allah knows best — **Wallahu A'lam (والله أعلم)**.
                """.trimIndent(),
                followUpSuggestions = listOf(
                    "Tell me the story of Prophet Muhammad ﷺ",
                    "Tell me the story of Prophet Yusuf (AS)",
                    "What lessons do we learn from Prophet Musa (AS)?"
                )
            )
        }
    }

    private fun buildHadithBasedReply(
        query: String,
        hadiths: List<DailyHadith>,
        lang: AppLanguage
    ): MuftiFallbackResponse {
        val body = hadiths.joinToString("\n\n") { h ->
            buildString {
                if (h.arabicText.isNotBlank()) {
                    append(h.arabicText).append('\n')
                }
                append("\"").append(h.localizedText(lang)).append("\"")
                if (h.referenceSource.isNotBlank()) {
                    append(" — **").append(h.referenceSource).append("**")
                }
                val exp = h.localizedExplanation(lang)
                if (exp.isNotBlank()) {
                    append("\n- ").append(exp)
                }
            }
        }
        return if (lang == AppLanguage.BANGLA) {
            MuftiFallbackResponse(
                replyText = """
বিসমিল্লাহির রাহমানির রাহীম। আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহ।

### আপনার প্রশ্নের আলোকে সহীহ হাদীস ও ব্যাখ্যা
আপনার প্রশ্ন: *"$query"*

$body

### আমলী পরামর্শ
- প্রামাণ্য হাদীসগুলো গভীরভাবে অনুধাবন করে জীবনে আমল করুন এবং ব্যক্তিগত জটিল ফতোয়ার জন্য যোগ্য আলেমদের পরামর্শ নিন।

আল্লাহই সর্বাধিক জ্ঞাত — **ওয়াল্লাহু আ'লাম (والله أعلم)**।
                """.trimIndent(),
                followUpSuggestions = listOf(
                    "উত্তম চরিত্র (আখলাক) সম্পর্কে হাদীস বলুন",
                    "পাঁচ ওয়াক্ত নামাজের ফজিলত কী?",
                    "সকাল-সন্ধ্যার মাসনূন জিকির কী কী?"
                )
            )
        } else {
            MuftiFallbackResponse(
                replyText = """
Bismillahir Rahmanir Rahim. Assalamu Alaikum wa Rahmatullahi wa Barakatuh.

### Authentic Hadith Guidance
Regarding your question: *"$query"*

$body

### Practical Reflection
- Strive to put these authentic Prophetic teachings into practice consistently, and for binding personal legal rulings (Fatwa), always consult a qualified local scholar.

And Allah knows best — **Wallahu A'lam (والله أعلم)**.
                """.trimIndent(),
                followUpSuggestions = listOf(
                    "Explain the virtues of good character (Akhlaq)",
                    "How do I perform Wudu and Salah correctly?",
                    "Share authentic Duas for peace and protection"
                )
            )
        }
    }

    private fun buildQuizKnowledgeReply(
        question: String,
        arabic: String,
        explanation: String,
        ref: String,
        lang: AppLanguage
    ): MuftiFallbackResponse {
        val arabicPart = if (arabic.isNotBlank()) "\n$arabic\n" else ""
        return if (lang == AppLanguage.BANGLA) {
            MuftiFallbackResponse(
                replyText = """
বিসমিল্লাহির রাহমানির রাহীম। আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহ।

### প্রামাণিক উত্তর ও ব্যাখ্যা
**বিষয়:** $question$arabicPart
$explanation

### তথ্যসূত্র
- **${ref.ifBlank { "কুরআন ও সহীহ হাদীস" }}**

আল্লাহই সর্বাধিক জ্ঞাত — **ওয়াল্লাহু আ'লাম (والله أعلم)**।
                """.trimIndent(),
                followUpSuggestions = listOf(
                    "ইসলামের ৫ স্তম্ভ সম্পর্কে বিস্তারিত বলুন",
                    "ওযু ও নামাজের ফরজগুলো কী কী?",
                    "খাঁটি তাওবা করার নিয়ম কী?"
                )
            )
        } else {
            MuftiFallbackResponse(
                replyText = """
Bismillahir Rahmanir Rahim. Assalamu Alaikum wa Rahmatullahi wa Barakatuh.

### Authentic Answer & Explanation
**Topic:** $question$arabicPart
$explanation

### Reference
- **${ref.ifBlank { "Noble Quran & Sahih Hadith" }}**

And Allah knows best — **Wallahu A'lam (والله أعلم)**.
                """.trimIndent(),
                followUpSuggestions = listOf(
                    "Explain the 5 pillars of Islam and 6 pillars of Iman",
                    "What are the pillars of Salah?",
                    "How do I make sincere Tawbah?"
                )
            )
        }
    }

    private fun buildGeneralGuidanceReply(query: String, lang: AppLanguage): MuftiFallbackResponse {
        return if (lang == AppLanguage.BANGLA) {
            MuftiFallbackResponse(
                replyText = """
বিসমিল্লাহির রাহমানির রাহীম। আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহ।

### আপনার প্রশ্নের উত্তর
আপনি জিজ্ঞাসা করেছেন: *"$query"*

ইসলামের প্রতিটি বিধান দুটি বিশুদ্ধ উৎসের ওপর প্রতিষ্ঠিত: **পবিত্র কুরআন** ও **সহীহ সুন্নাহ**, এবং জটিল বা ব্যক্তিগত পরিস্থিতিভিত্তিক ফতোয়ার জন্য একজন যোগ্য স্থানীয় মুফতির সরাসরি পরামর্শ নেওয়া উত্তম।

### যেসব বিষয়ে আমি এখনই দলিলসহ বিস্তারিত উত্তর দিতে পারি
- **ওযু, ফরজ গোসল ও তায়াম্মুম** — ফরজ, সুন্নত ও ওযু ভঙ্গের কারণ
- **নামাজ, কাজা নামাজ, বিতর ও তাহাজ্জুদ** — ফরজ ও মনোযোগ বাড়ানোর উপায়
- **রোজা, রমজান, যাকাত ও হজ** — নিসাব, হিসাব ও জরুরি মাসআলা
- **তাওবা, দুশ্চিন্তা দূর করার দোয়া, ইস্তিখারা ও রুকইয়াহ** — আরবি দোয়া ও অর্থসহ
- **পিতামাতার হক, বিবাহ, হালাল-হারাম, সুদ ও উত্তম চরিত্র**
- **নবী-রাসূলগণের কাহিনী (কাসাসুল আম্বিয়া)** — আদম (আ.) থেকে মুহাম্মাদ ﷺ পর্যন্ত

বিষয়টির নাম স্পষ্টভাবে লিখে আবার প্রশ্ন করুন (যেমন: *"ওযু ভঙ্গের কারণ কী?"*, *"যাকাতের নিসাব কত?"*, বা *"দুশ্চিন্তার দোয়া"*) — ইনশাআল্লাহ বিস্তারিত কুরআন-হাদীসের দলিলসহ উত্তর দেব।

আল্লাহই সর্বাধিক জ্ঞাত — **ওয়াল্লাহু আ'লাম (والله أعلم)**।
                """.trimIndent(),
                followUpSuggestions = listOf(
                    "ওযু ও নামাজের ফরজ কী কী?",
                    "দুশ্চিন্তা ও হতাশা দূর করার সহীহ দোয়া কী?",
                    "খাঁটি তাওবা করার নিয়ম কী?"
                )
            )
        } else {
            MuftiFallbackResponse(
                replyText = """
Bismillahir Rahmanir Rahim. Assalamu Alaikum wa Rahmatullahi wa Barakatuh.

### Scholarly Guidance
Thank you for your question: *"$query"*

In Islamic jurisprudence (Fiqh), every ruling is carefully derived from the **Noble Quran**, **Sahih Sunnah**, and classical scholarly principles. For highly specific personal rulings (such as inheritance shares, complex business contracts, or divorce cases), consulting a qualified local Mufti in person is always the safest practice.

### Topics I Can Guide You Through Immediately with Quran & Hadith Proof
- **Purification & Worship**: Wudu, Ghusl, Tayammum, 5 Daily Prayers, Qada, Witr, Tahajjud
- **Fasting, Zakat & Hajj**: Ramadan rules, Nisab & 2.5% Zakat formula, Umrah & Hajj steps
- **Heart & Duas**: Sincere Tawbah, Duas for anxiety & stress, Salat al-Istikhara, Morning/Evening Adhkar, Ruqyah
- **Life & Ethics**: Rights of parents, Nikah & marriage, Halal & Riba, anger management & good character
- **Prophets & Quran**: Ayat al-Kursi, Surah Al-Mulk, and full Stories of the Prophets

Try asking with the specific Islamic topic (for example: *"How do I perform Ghusl?"*, *"What breaks a fast?"*, or *"Dua for anxiety"*) and I will provide the complete Quran & Sahih Hadith evidence.

And Allah knows best — **Wallahu A'lam (والله أعلم)**.
                """.trimIndent(),
                followUpSuggestions = listOf(
                    "What are the pillars of Salah and Wudu?",
                    "What are authentic Duas for anxiety and grief?",
                    "How do I calculate Zakat?"
                )
            )
        }
    }

    private val stopWords = setOf(
        "the", "and", "for", "with", "that", "this", "what", "how", "why", "who", "when", "where",
        "can", "does", "are", "was", "were", "have", "has", "about", "from", "into", "your", "our",
        "please", "tell", "explain", "islam", "islamic", "muslim", "allah", "কী", "কিভাবে", "কেন", "এবং", "জন্য"
    )
}
