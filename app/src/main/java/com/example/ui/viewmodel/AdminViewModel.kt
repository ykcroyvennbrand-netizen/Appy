package com.example.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.content.HadithCatalogRepository
import com.example.data.content.IslamicKnowledgeLibrary
import com.example.data.content.QuizCatalogRepository
import com.example.data.content.StoryCatalogRepository
import com.example.data.firebase.AdminRepository
import com.example.data.firebase.LearningRepository
import com.example.data.firebase.unwrapFirestoreThrowable
import com.example.data.model.AdminDashboardStats
import com.example.data.model.DailyHadith
import com.example.data.model.Lesson
import com.example.data.model.NoticeItem
import com.example.data.model.ProphetStory
import com.example.data.model.QuizCategory
import com.example.data.model.QuizQuestion
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.remote.AiMuftiService
import com.example.data.remote.ImageUploadService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminViewModel(
    private val adminRepository: AdminRepository,
    learningRepository: LearningRepository,
    private val imageUploadService: ImageUploadService,
    private val aiMuftiService: AiMuftiService,
    private val hadithCatalogRepository: HadithCatalogRepository = HadithCatalogRepository(null),
    private val storyCatalogRepository: StoryCatalogRepository = StoryCatalogRepository(null),
    private val quizCatalogRepository: QuizCatalogRepository = QuizCatalogRepository(null)
) : ViewModel() {

    private val _builtinCategories = MutableStateFlow(quizCatalogRepository.getCategories())
    private val _builtinLessons = MutableStateFlow(quizCatalogRepository.getLessons())
    private val _builtinQuestions = MutableStateFlow(quizCatalogRepository.getCachedOrFallback())
    private val _builtinHadiths = MutableStateFlow(hadithCatalogRepository.getCachedOrFallback())
    private val _builtinStories = MutableStateFlow(storyCatalogRepository.getCachedOrFallback())

    init {
        viewModelScope.launch {
            runCatching {
                _builtinCategories.value = quizCatalogRepository.getCategories()
                _builtinLessons.value = quizCatalogRepository.getLessons()
                _builtinQuestions.value = quizCatalogRepository.getCatalog()
            }
            runCatching {
                _builtinHadiths.value = hadithCatalogRepository.getCatalog()
            }
            runCatching {
                _builtinStories.value = storyCatalogRepository.getCatalog()
            }
        }
    }

    val users: StateFlow<List<UserProfile>> = adminRepository.observeAllUsers()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val remoteCategories: StateFlow<List<QuizCategory>> =
        learningRepository.observeCategories(includeInactive = true)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val remoteLessons: StateFlow<List<Lesson>> =
        learningRepository.observeLessons(includeUnpublished = true)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val remoteQuestions: StateFlow<List<QuizQuestion>> =
        learningRepository.observeAllQuestions()
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val remoteHadiths: StateFlow<List<DailyHadith>> =
        learningRepository.observeDailyHadiths(includeInactive = true)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val remoteStories: StateFlow<List<ProphetStory>> =
        learningRepository.observeProphetStories(includeInactive = true)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val firestoreCategoryIds: StateFlow<Set<String>> = remoteCategories
        .map { list -> list.map { it.id }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val firestoreLessonIds: StateFlow<Set<String>> = remoteLessons
        .map { list -> list.map { it.id }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val firestoreQuestionIds: StateFlow<Set<String>> = remoteQuestions
        .map { list -> list.map { it.id }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val firestoreHadithIds: StateFlow<Set<String>> = remoteHadiths
        .map { list -> list.map { it.id }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val firestoreStoryIds: StateFlow<Set<String>> = remoteStories
        .map { list -> list.map { it.id }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val categories: StateFlow<List<QuizCategory>> = combine(
        remoteCategories,
        _builtinCategories
    ) { remote, builtin ->
        val merged = LinkedHashMap<String, QuizCategory>()
        remote.forEach { cat -> merged[cat.titleEn.trim().lowercase()] = cat }
        builtin.forEach { cat ->
            val key = cat.titleEn.trim().lowercase()
            if (!merged.containsKey(key)) merged[key] = cat
        }
        merged.values.sortedBy { it.orderIndex }
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), _builtinCategories.value)

    val lessons: StateFlow<List<Lesson>> = combine(
        remoteLessons,
        remoteCategories,
        _builtinCategories,
        _builtinLessons
    ) { rLessons, rCats, bCats, bLessons ->
        val catIdMap = buildCategoryIdMap(rCats, bCats)
        val seenIds = HashSet<String>(rLessons.size + bLessons.size)
        val seenCatLevels = HashSet<Pair<String, Long>>(rLessons.size + bLessons.size)
        val out = ArrayList<Lesson>(rLessons.size + bLessons.size)
        rLessons.forEach { l ->
            seenIds.add(l.id)
            seenCatLevels.add(l.categoryId to l.levelNumber)
            out.add(l)
        }
        bLessons.forEach { l ->
            val mappedCatId = catIdMap[l.categoryId] ?: l.categoryId
            if (seenIds.add(l.id) && seenCatLevels.add(mappedCatId to l.levelNumber)) {
                out.add(l.copy(categoryId = mappedCatId))
            }
        }
        out.sortedWith(compareBy<Lesson> { it.categoryId }.thenBy { it.levelNumber }.thenBy { it.orderIndex })
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), _builtinLessons.value)

    val questions: StateFlow<List<QuizQuestion>> = combine(
        remoteQuestions,
        _builtinQuestions
    ) { remote, builtin ->
        val seenIds = HashSet<String>(remote.size + builtin.size)
        val seenTexts = HashSet<String>(remote.size + builtin.size)
        val out = ArrayList<QuizQuestion>(remote.size + builtin.size)
        remote.forEach { q ->
            seenIds.add(q.id)
            seenTexts.add(q.questionEn.trim().lowercase())
            out.add(q)
        }
        builtin.forEach { q ->
            val textKey = q.questionEn.trim().lowercase()
            if (seenIds.add(q.id) && seenTexts.add(textKey)) {
                out.add(q)
            }
        }
        out
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), _builtinQuestions.value)

    val dailyHadiths: StateFlow<List<DailyHadith>> = combine(
        remoteHadiths,
        _builtinHadiths
    ) { remote, builtin ->
        val seenIds = HashSet<String>(remote.size + builtin.size)
        val seenTexts = HashSet<String>(remote.size + builtin.size)
        val out = ArrayList<DailyHadith>(remote.size + builtin.size)
        remote.forEach { h ->
            seenIds.add(h.id)
            seenTexts.add(h.textEn.trim().lowercase())
            out.add(h)
        }
        builtin.forEach { h ->
            val key = h.textEn.trim().lowercase()
            if (seenIds.add(h.id) && seenTexts.add(key)) {
                out.add(h)
            }
        }
        out
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), _builtinHadiths.value)

    val notices: StateFlow<List<NoticeItem>> = adminRepository.observeAllNotices()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val prophetStories: StateFlow<List<ProphetStory>> = combine(
        remoteStories,
        _builtinStories
    ) { remote, builtin ->
        val seenKeys = HashSet<String>(remote.size + builtin.size)
        val out = ArrayList<ProphetStory>(remote.size + builtin.size)
        remote.forEach { s ->
            seenKeys.add(StoryCatalogRepository.canonicalKey(s))
            out.add(s)
        }
        builtin.forEach { s ->
            if (seenKeys.add(StoryCatalogRepository.canonicalKey(s))) {
                out.add(s)
            }
        }
        out.sortedBy { it.orderIndex }
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), _builtinStories.value)

    val stats: StateFlow<AdminDashboardStats> = combine(
        users,
        categories,
        lessons,
        questions,
        dailyHadiths,
        prophetStories,
        notices
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        val uList = arr[0] as List<UserProfile>
        @Suppress("UNCHECKED_CAST")
        val cList = arr[1] as List<QuizCategory>
        @Suppress("UNCHECKED_CAST")
        val lList = arr[2] as List<Lesson>
        @Suppress("UNCHECKED_CAST")
        val qList = arr[3] as List<QuizQuestion>
        @Suppress("UNCHECKED_CAST")
        val hList = arr[4] as List<DailyHadith>
        @Suppress("UNCHECKED_CAST")
        val sList = arr[5] as List<ProphetStory>
        @Suppress("UNCHECKED_CAST")
        val nList = arr[6] as List<NoticeItem>

        AdminDashboardStats(
            totalUsers = uList.count { it.resolvedRole != UserRole.GUEST },
            guestLearners = uList.count { it.resolvedRole == UserRole.GUEST },
            totalCategories = cList.size,
            totalLessons = lList.size,
            totalQuestions = qList.size,
            totalHadiths = hList.size,
            totalStories = sList.size,
            activeNotices = nList.count { it.active }
        )
    }.catch { error ->
        unwrapFirestoreThrowable(error)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AdminDashboardStats())

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    fun clearStatus() {
        _statusMessage.value = null
        _successMessage.value = null
    }

    fun isImageHostingConfigured(): Boolean = imageUploadService.isUploadConfigured()

    fun uploadCategoryIcon(context: Context, uri: Uri, onUrlReady: (String) -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = imageUploadService.uploadImage(context, uri)
            res.onSuccess { url ->
                onUrlReady(url)
            }.onFailure { err ->
                _statusMessage.value = err.localizedMessage ?: "Icon upload failed"
            }
            _isBusy.value = false
        }
    }

    fun saveCategory(category: QuizCategory, onDone: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = adminRepository.saveCategory(category)
            _isBusy.value = false
            if (res.isSuccess) {
                onDone()
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to save category"
            }
        }
    }

    fun deleteCategory(categoryId: String) {
        viewModelScope.launch {
            val res = adminRepository.deleteCategory(categoryId)
            if (res.isFailure) {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Delete failed"
            }
        }
    }

    fun saveLesson(lesson: Lesson, onDone: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = adminRepository.saveLesson(lesson)
            _isBusy.value = false
            if (res.isSuccess) onDone()
            else _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to save lesson"
        }
    }

    fun deleteLesson(lessonId: String) {
        viewModelScope.launch {
            val res = adminRepository.deleteLesson(lessonId)
            if (res.isFailure) _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Delete failed"
        }
    }

    fun saveQuestion(question: QuizQuestion, onDone: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = adminRepository.saveQuestion(question)
            _isBusy.value = false
            if (res.isSuccess) onDone()
            else _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to save question"
        }
    }

    fun deleteQuestion(questionId: String) {
        viewModelScope.launch {
            val res = adminRepository.deleteQuestion(questionId)
            if (res.isFailure) _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Delete failed"
        }
    }

    fun saveDailyHadith(hadith: DailyHadith, onDone: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = adminRepository.saveDailyHadith(hadith)
            _isBusy.value = false
            if (res.isSuccess) onDone()
            else _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to save daily hadith"
        }
    }

    fun deleteDailyHadith(hadithId: String) {
        viewModelScope.launch {
            val res = adminRepository.deleteDailyHadith(hadithId)
            if (res.isFailure) _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Delete failed"
        }
    }

    fun saveProphetStory(story: ProphetStory, onDone: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = adminRepository.saveProphetStory(story)
            _isBusy.value = false
            if (res.isSuccess) {
                _successMessage.value = "Story published!"
                onDone()
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to save story"
            }
        }
    }

    fun deleteProphetStory(storyId: String) {
        viewModelScope.launch {
            val res = adminRepository.deleteProphetStory(storyId)
            if (res.isFailure) _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Delete failed"
        }
    }

    fun saveNotice(notice: NoticeItem, onDone: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = adminRepository.saveNotice(notice)
            _isBusy.value = false
            if (res.isSuccess) onDone()
            else _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to save notice"
        }
    }

    fun deleteNotice(noticeId: String) {
        viewModelScope.launch {
            val res = adminRepository.deleteNotice(noticeId)
            if (res.isFailure) _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Delete failed"
        }
    }

    fun updateAdminRole(targetUid: String, grantAdmin: Boolean, permissions: List<String>, onDone: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = adminRepository.updateAdminRole(targetUid, grantAdmin, permissions)
            _isBusy.value = false
            if (res.isSuccess) onDone()
            else _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to update role"
        }
    }

    fun publishStarterIslamicLibrary(successLabel: String) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            _statusMessage.value = null
            _successMessage.value = null

            val allBuiltinCategories = quizCatalogRepository.getCategories()
            val allBuiltinLessons = quizCatalogRepository.getLessons()
            val allBuiltinQuestions = runCatching { quizCatalogRepository.getCatalog() }
                .getOrDefault(_builtinQuestions.value)
            val allBuiltinHadiths = runCatching { hadithCatalogRepository.getCatalog() }
                .getOrDefault(_builtinHadiths.value)
            val allBuiltinStories = runCatching { storyCatalogRepository.getCatalog() }
                .getOrDefault(_builtinStories.value)

            _builtinCategories.value = allBuiltinCategories
            _builtinLessons.value = allBuiltinLessons
            _builtinQuestions.value = allBuiltinQuestions
            _builtinHadiths.value = allBuiltinHadiths
            _builtinStories.value = allBuiltinStories

            val rCats = remoteCategories.value
            val rLessons = remoteLessons.value
            val rQuestions = remoteQuestions.value
            val rHadiths = remoteHadiths.value
            val rStories = remoteStories.value

            val catIdMap = buildCategoryIdMap(rCats, allBuiltinCategories)
            val existingCatTitles = rCats.map { it.titleEn.trim().lowercase() }.toSet()
            val existingCatIds = rCats.map { it.id }.toSet()
            val catsToPublish = allBuiltinCategories.filter { cat ->
                !existingCatIds.contains(cat.id) &&
                    !existingCatTitles.contains(cat.titleEn.trim().lowercase())
            }.map { it.copy(active = true) }

            val existingLessonsByCatLevel = rLessons.associateBy { it.categoryId to it.levelNumber }
            val existingLessonIds = rLessons.map { it.id }.toSet()
            val resolvedLessonIdMap = HashMap<String, String>(allBuiltinLessons.size)
            val lessonsToPublish = allBuiltinLessons.mapNotNull { lesson ->
                val targetCatId = catIdMap[lesson.categoryId] ?: lesson.categoryId
                val existing = existingLessonsByCatLevel[targetCatId to lesson.levelNumber]
                when {
                    existing != null -> {
                        resolvedLessonIdMap[lesson.id] = existing.id
                        null
                    }
                    existingLessonIds.contains(lesson.id) -> {
                        resolvedLessonIdMap[lesson.id] = lesson.id
                        null
                    }
                    else -> {
                        resolvedLessonIdMap[lesson.id] = lesson.id
                        lesson.copy(categoryId = targetCatId, published = true)
                    }
                }
            }

            val existingQuestionIds = rQuestions.map { it.id }.toSet()
            val existingQuestionTexts = rQuestions.map { it.questionEn.trim().lowercase() }.toSet()
            val questionsToPublish = allBuiltinQuestions.filter { q ->
                !existingQuestionIds.contains(q.id) &&
                    !existingQuestionTexts.contains(q.questionEn.trim().lowercase())
            }.map { q ->
                val mappedCat = catIdMap[q.categoryId] ?: q.categoryId
                val mappedLesson = resolvedLessonIdMap[q.lessonId] ?: q.lessonId
                q.copy(categoryId = mappedCat, lessonId = mappedLesson)
            }

            val existingHadithIds = rHadiths.map { it.id }.toSet()
            val existingHadithTexts = rHadiths.map { it.textEn.trim().lowercase() }.toSet()
            val hadithsToPublish = allBuiltinHadiths.filter { h ->
                !existingHadithIds.contains(h.id) &&
                    !existingHadithTexts.contains(h.textEn.trim().lowercase())
            }.map { it.copy(active = true) }

            val existingStoryIds = rStories.map { it.id }.toSet()
            val existingStoryKeys = rStories.map { StoryCatalogRepository.canonicalKey(it) }.toSet()
            val storiesToPublish = allBuiltinStories.mapIndexedNotNull { idx, story ->
                val key = StoryCatalogRepository.canonicalKey(story)
                if (!existingStoryIds.contains(story.id) && !existingStoryKeys.contains(key)) {
                    story.copy(orderIndex = idx.toLong(), active = true)
                } else {
                    null
                }
            }

            val catRes = adminRepository.publishCategoriesBatch(catsToPublish)
            if (catRes.isFailure) {
                _isBusy.value = false
                _statusMessage.value = catRes.exceptionOrNull()?.localizedMessage ?: "Category batch publish failed"
                return@launch
            }
            val lessonRes = adminRepository.publishLessonsBatch(lessonsToPublish)
            if (lessonRes.isFailure) {
                _isBusy.value = false
                _statusMessage.value = lessonRes.exceptionOrNull()?.localizedMessage ?: "Lesson batch publish failed"
                return@launch
            }
            val qRes = adminRepository.publishQuestionsBatch(questionsToPublish)
            if (qRes.isFailure) {
                _isBusy.value = false
                _statusMessage.value = qRes.exceptionOrNull()?.localizedMessage ?: "Questions batch publish failed"
                return@launch
            }
            val hRes = adminRepository.publishHadithsBatch(hadithsToPublish)
            if (hRes.isFailure) {
                _isBusy.value = false
                _statusMessage.value = hRes.exceptionOrNull()?.localizedMessage ?: "Hadiths batch publish failed"
                return@launch
            }
            val sRes = adminRepository.publishStoriesBatch(storiesToPublish)
            if (sRes.isFailure) {
                _isBusy.value = false
                _statusMessage.value = sRes.exceptionOrNull()?.localizedMessage ?: "Stories batch publish failed"
                return@launch
            }

            val publishedCats = catRes.getOrDefault(0)
            val publishedLessons = lessonRes.getOrDefault(0)
            val publishedQuestions = qRes.getOrDefault(0)
            val publishedHadiths = hRes.getOrDefault(0)
            val publishedStories = sRes.getOrDefault(0)

            _isBusy.value = false
            if (publishedCats > 0 || publishedLessons > 0 || publishedQuestions > 0 || publishedHadiths > 0 || publishedStories > 0) {
                _successMessage.value = "$successLabel ($publishedCats categories, $publishedLessons lessons, $publishedQuestions questions, $publishedHadiths Hadiths, $publishedStories stories)"
            } else {
                _successMessage.value = "$successLabel (${categories.value.size} categories, ${lessons.value.size} lessons, ${questions.value.size} questions, ${dailyHadiths.value.size} Hadiths, ${prophetStories.value.size} stories synced)"
            }
        }
    }

    private fun buildCategoryIdMap(
        remoteCats: List<QuizCategory>,
        builtinCats: List<QuizCategory>
    ): Map<String, String> {
        val byTitle = remoteCats.associateBy { it.titleEn.trim().lowercase() }
        val map = HashMap<String, String>(builtinCats.size)
        builtinCats.forEach { b ->
            val match = byTitle[b.titleEn.trim().lowercase()]
            map[b.id] = match?.id ?: b.id
        }
        return map
    }

    fun generateAndPublishHadiths(topic: String, count: Int, onDone: (Int) -> Unit) {
        val clean = topic.trim()
        if (clean.isBlank() || _isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            _statusMessage.value = null
            val curated = IslamicKnowledgeLibrary.getHadiths(clean).take(count.coerceIn(1, 10))
            val gen = if (aiMuftiService.isConfigured()) {
                aiMuftiService.generateHadithCollection(topic = clean, count = count)
            } else {
                Result.success(curated)
            }
            val list = gen.getOrElse { curated }
            if (list.isNotEmpty()) {
                var savedCount = 0
                list.forEach { hadith ->
                    val saveRes = adminRepository.saveDailyHadith(
                        hadith.copy(id = "", topic = hadith.topic.ifBlank { clean }, active = true)
                    )
                    if (saveRes.isSuccess) savedCount++
                }
                _isBusy.value = false
                if (savedCount > 0) {
                    _successMessage.value = "Published $savedCount Hadiths to Firestore!"
                    onDone(savedCount)
                } else _statusMessage.value = "Failed to save Hadiths to Firestore."
            } else {
                _isBusy.value = false
                _statusMessage.value = gen.exceptionOrNull()?.localizedMessage ?: "Generation failed"
            }
        }
    }

    fun generateAndPublishProphetStory(prophetName: String, onDone: () -> Unit) {
        val clean = prophetName.trim()
        if (clean.isBlank() || _isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            _statusMessage.value = null
            val curated = IslamicKnowledgeLibrary.findProphetStory(clean)
            val gen = if (aiMuftiService.isConfigured()) {
                aiMuftiService.generateProphetStory(clean)
            } else {
                curated?.let { Result.success(it) } ?: Result.failure(IllegalStateException("Gemini key not configured and no built-in story matched '$clean'."))
            }
            val story = gen.getOrElse { err ->
                if (curated != null) curated
                else {
                    _isBusy.value = false
                    _statusMessage.value = err.localizedMessage ?: "Story generation failed"
                    return@launch
                }
            }
            val saveRes = adminRepository.saveProphetStory(
                story.copy(id = "", orderIndex = prophetStories.value.size.toLong(), active = true)
            )
            _isBusy.value = false
            if (saveRes.isSuccess) {
                _successMessage.value = "Published story of ${story.prophetNameEn}!"
                onDone()
            } else {
                _statusMessage.value = saveRes.exceptionOrNull()?.localizedMessage ?: "Failed to save story"
            }
        }
    }

    fun generateAndPublishLessonWithQuiz(
        topic: String,
        titleBn: String,
        iconKey: String,
        questionCount: Int,
        onDone: (Int) -> Unit
    ) {
        val clean = topic.trim()
        if (clean.isBlank() || _isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            _statusMessage.value = null

            val existingCategory = categories.value.firstOrNull {
                it.titleEn.equals(clean, ignoreCase = true)
            }
            val categoryId = existingCategory?.id ?: adminRepository.saveCategory(
                QuizCategory(
                    titleEn = clean,
                    titleBn = titleBn.ifBlank { clean },
                    descriptionEn = "Authentic lessons & quiz on $clean",
                    descriptionBn = "${titleBn.ifBlank { clean }} বিষয়ক প্রামাণিক পাঠ ও কুইজ",
                    iconName = iconKey.ifBlank { "menu_book" },
                    orderIndex = categories.value.size.toLong(),
                    active = true
                )
            ).getOrElse { err ->
                _isBusy.value = false
                _statusMessage.value = err.localizedMessage ?: "Failed to create category"
                return@launch
            }

            val existingInCat = lessons.value.count { it.categoryId == categoryId }
            val lessonId = adminRepository.saveLesson(
                Lesson(
                    categoryId = categoryId,
                    titleEn = "$clean — Level ${existingInCat + 1}",
                    titleBn = "${titleBn.ifBlank { clean }} — ধাপ ${existingInCat + 1}",
                    descriptionEn = "Quiz guided by authentic Quran & Sunnah references",
                    descriptionBn = "কুরআন ও সুন্নাহর প্রামাণিক সূত্রভিত্তিক কুইজ",
                    levelNumber = (existingInCat + 1).toLong(),
                    xpReward = (questionCount * 5L).coerceAtLeast(20L),
                    orderIndex = existingInCat.toLong(),
                    published = true
                )
            ).getOrElse { err ->
                _isBusy.value = false
                _statusMessage.value = err.localizedMessage ?: "Failed to create lesson"
                return@launch
            }

            val fallback = IslamicKnowledgeLibrary.getQuizQuestions(clean, questionCount)
            val qRes = if (aiMuftiService.isConfigured()) {
                aiMuftiService.generateQuizQuestions(
                    topic = clean,
                    count = questionCount,
                    categoryId = categoryId,
                    lessonId = lessonId
                )
            } else {
                Result.success(fallback)
            }
            val list = qRes.getOrElse { fallback }
            if (list.isNotEmpty()) {
                var savedCount = 0
                list.forEach { q ->
                    val res = adminRepository.saveQuestion(q.copy(id = "", lessonId = lessonId, categoryId = categoryId))
                    if (res.isSuccess) savedCount++
                }
                _isBusy.value = false
                if (savedCount > 0) onDone(savedCount)
                else _statusMessage.value = "Lesson created, but saving questions failed."
            } else {
                _isBusy.value = false
                _statusMessage.value = qRes.exceptionOrNull()?.localizedMessage ?: "Quiz generation failed"
            }
        }
    }
}
