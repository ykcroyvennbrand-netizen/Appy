package com.example

import android.app.Application
import android.util.Log
import com.example.data.content.HadithCatalogRepository
import com.example.data.content.IslamicKnowledgeLibrary
import com.example.data.content.QuizCatalogRepository
import com.example.data.content.StoryCatalogRepository
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Custom Application class that guards early SDK initialization against edge-case
 * crashes on cold start, low-memory restoration, or secondary processes, and pre-warms
 * the 1,000 Hadiths, 1,000 Quiz Questions, and 50 Stories catalogs on IO threads.
 */
class IslamicQuizApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var hadithCatalogRepository: HadithCatalogRepository
        private set
    lateinit var storyCatalogRepository: StoryCatalogRepository
        private set
    lateinit var quizCatalogRepository: QuizCatalogRepository
        private set

    override fun onCreate() {
        super.onCreate()
        runCatching {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
        }.onFailure { err ->
            Log.w("IslamicQuizApp", "Early Firebase initialization skipped safely", err)
        }

        hadithCatalogRepository = HadithCatalogRepository(applicationContext)
        storyCatalogRepository = StoryCatalogRepository(applicationContext)
        quizCatalogRepository = QuizCatalogRepository(applicationContext)

        IslamicKnowledgeLibrary.attachCatalogs(
            hadithRepo = hadithCatalogRepository,
            storyRepo = storyCatalogRepository,
            quizRepo = quizCatalogRepository
        )

        appScope.launch {
            runCatching { hadithCatalogRepository.getCatalog() }
            runCatching { storyCatalogRepository.getCatalog() }
            runCatching { quizCatalogRepository.getCatalog() }
        }
    }
}
