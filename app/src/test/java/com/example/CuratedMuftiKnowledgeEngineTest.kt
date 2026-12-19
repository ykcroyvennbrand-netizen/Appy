package com.example

import com.example.data.content.CuratedMuftiKnowledgeEngine
import com.example.data.model.AiMuftiContext
import com.example.localization.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CuratedMuftiKnowledgeEngineTest {

    @Test
    fun detectsBanglaAndBanglishLanguage() {
        assertEquals(
            AppLanguage.BANGLA,
            CuratedMuftiKnowledgeEngine.detectResponseLanguage("নামাজ কিভাবে পড়ব?", AppLanguage.ENGLISH)
        )
        assertEquals(
            AppLanguage.BANGLA,
            CuratedMuftiKnowledgeEngine.detectResponseLanguage("oju kivabe korbo?", AppLanguage.ENGLISH)
        )
        assertEquals(
            AppLanguage.ENGLISH,
            CuratedMuftiKnowledgeEngine.detectResponseLanguage("How do I perform Wudu?", AppLanguage.ENGLISH)
        )
    }

    @Test
    fun answersGreetingWarmlyInBothLanguages() {
        val en = CuratedMuftiKnowledgeEngine.generateAnswer("Assalamu Alaikum", AppLanguage.ENGLISH, null)
        assertTrue(en.replyText.contains("Wa Alaikum Assalam"))
        assertTrue(en.followUpSuggestions.isNotEmpty())

        val bn = CuratedMuftiKnowledgeEngine.generateAnswer("আসসালামু আলাইকুম", AppLanguage.BANGLA, null)
        assertTrue(bn.replyText.contains("আলাইকুমুস সালাম"))
        assertTrue(bn.followUpSuggestions.isNotEmpty())
    }

    @Test
    fun answersFiqhQuestionsWithScholarlyStructureAndReferences() {
        val wudu = CuratedMuftiKnowledgeEngine.generateAnswer("How to make wudu and what breaks it?", AppLanguage.ENGLISH, null)
        assertTrue(wudu.replyText.contains("###"))
        assertTrue(wudu.replyText.contains("Wallahu A'lam") || wudu.replyText.contains("Allah knows best"))
        assertTrue(wudu.followUpSuggestions.size >= 2)

        val zakatBn = CuratedMuftiKnowledgeEngine.generateAnswer("যাকাত কার উপর ফরজ এবং নিসাব কত?", AppLanguage.BANGLA, null)
        assertTrue(zakatBn.replyText.contains("২.৫%") || zakatBn.replyText.contains("2.5%"))
        assertTrue(zakatBn.replyText.contains("###"))
    }

    @Test
    fun answersAttachedContextQuestions() {
        val ctx = AiMuftiContext(
            questionText = "Actions are judged by intentions",
            arabicText = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ",
            explanation = "Every deed depends on sincere intention for Allah.",
            referenceSource = "Sahih al-Bukhari 1"
        )
        val res = CuratedMuftiKnowledgeEngine.generateAnswer("Please explain this hadith", AppLanguage.ENGLISH, ctx)
        assertTrue(res.replyText.contains("Sahih al-Bukhari 1"))
        assertTrue(res.replyText.contains("إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ"))
    }

    @Test
    fun answersProphetStoryQueries() {
        val story = CuratedMuftiKnowledgeEngine.generateAnswer("Tell me the story of Prophet Yusuf", AppLanguage.ENGLISH, null)
        assertTrue(story.replyText.contains("Yusuf"))
        assertTrue(story.replyText.contains("###"))
    }
}
