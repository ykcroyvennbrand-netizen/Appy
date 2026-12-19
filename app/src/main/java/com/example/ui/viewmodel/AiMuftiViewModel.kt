package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.content.CuratedMuftiKnowledgeEngine
import com.example.data.content.HadithCatalogRepository
import com.example.data.content.IslamicKnowledgeLibrary
import com.example.data.content.QuizCatalogRepository
import com.example.data.content.StoryCatalogRepository
import com.example.data.content.StoryProgressPreferences
import com.example.data.content.TopicCount
import com.example.data.firebase.LearningRepository
import com.example.data.firebase.VaultAndNoticeRepository
import com.example.data.firebase.unwrapFirestoreThrowable
import com.example.data.model.AiChatMessage
import com.example.data.model.AiChatSession
import com.example.data.model.AiMuftiContext
import com.example.data.model.BookmarkItem
import com.example.data.model.DailyHadith
import com.example.data.model.Lesson
import com.example.data.model.ProphetStory
import com.example.data.model.QuizQuestion
import com.example.data.model.StoryCategory
import com.example.data.model.UiState
import com.example.data.remote.AiMuftiService
import com.example.localization.AppLanguage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

enum class AiMuftiMode {
    ASK,
    HADITHS,
    STORIES,
    QUIZ
}

@OptIn(ExperimentalCoroutinesApi::class)
class AiMuftiViewModel(
    private val currentUserId: String,
    private val learningRepository: LearningRepository? = null,
    private val vaultRepository: VaultAndNoticeRepository? = null,
    private val aiMuftiService: AiMuftiService,
    private val hadithCatalogRepository: HadithCatalogRepository = HadithCatalogRepository(null),
    private val storyCatalogRepository: StoryCatalogRepository = StoryCatalogRepository(null),
    private val quizCatalogRepository: QuizCatalogRepository = QuizCatalogRepository(null),
    private val storyProgressPreferences: StoryProgressPreferences? = null,
    private val onOfflineBookmark: ((BookmarkItem) -> Unit)? = null
) : ViewModel() {

    val isLiveAiAvailable: Boolean = aiMuftiService.isConfigured()

    val sessionsState: StateFlow<UiState<List<AiChatSession>>> =
        if (vaultRepository == null) {
            flowOf<UiState<List<AiChatSession>>>(UiState.Success(emptyList()))
                .stateIn(viewModelScope, SharingStarted.Eagerly, UiState.Success(emptyList()))
        } else {
            vaultRepository.observeAiChatSessions(currentUserId)
                .map<List<AiChatSession>, UiState<List<AiChatSession>>> { UiState.Success(it) }
                .catch { error ->
                    val root = unwrapFirestoreThrowable(error)
                    emit(UiState.Error(root.localizedMessage ?: "Failed to load chat history"))
                }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
        }

    private val _activeSessionId = MutableStateFlow<String?>(null)
    val activeSessionId: StateFlow<String?> = _activeSessionId.asStateFlow()

    // Local in-memory messages for instant optimistic display & seamless offline fallback
    private val _localMessages = MutableStateFlow<List<AiChatMessage>>(emptyList())

    private val firestoreMessagesFlow = _activeSessionId.flatMapLatest { sessionId ->
        if (vaultRepository == null || sessionId.isNullOrBlank()) {
            flowOf(emptyList())
        } else {
            vaultRepository.observeAiChatMessages(sessionId, currentUserId)
                .catch { error ->
                    Log.w("AiMuftiVM", "Error loading messages", unwrapFirestoreThrowable(error))
                    emit(emptyList())
                }
        }
    }

    val messagesState: StateFlow<List<AiChatMessage>> =
        combine(firestoreMessagesFlow, _localMessages) { remote, local ->
            if (remote.isEmpty()) {
                local
            } else if (local.isEmpty()) {
                remote
            } else {
                val remoteFingerprints = remote.map { "${it.sender}|${it.text.take(80)}" }.toSet()
                val unsyncedLocal = local.filter { "${it.sender}|${it.text.take(80)}" !in remoteFingerprints }
                remote + unsyncedLocal
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _activeMode = MutableStateFlow(AiMuftiMode.ASK)
    val activeMode: StateFlow<AiMuftiMode> = _activeMode.asStateFlow()

    private val _pendingContext = MutableStateFlow<AiMuftiContext?>(null)
    val pendingContext: StateFlow<AiMuftiContext?> = _pendingContext.asStateFlow()

    private val _isSending = MutableStateFlow(false)
    val isSending: StateFlow<Boolean> = _isSending.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _followUpSuggestions = MutableStateFlow<List<String>>(emptyList())
    val followUpSuggestions: StateFlow<List<String>> = _followUpSuggestions.asStateFlow()

    private val _savedMessageIds = MutableStateFlow<Set<String>>(emptySet())
    val savedMessageIds: StateFlow<Set<String>> = _savedMessageIds.asStateFlow()

    val firestoreHadiths: StateFlow<List<DailyHadith>> =
        if (learningRepository == null) {
            MutableStateFlow<List<DailyHadith>>(emptyList()).asStateFlow()
        } else {
            learningRepository.observeDailyHadiths(includeInactive = false)
                .catch { emit(emptyList()) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        }

    val firestoreStories: StateFlow<List<ProphetStory>> =
        if (learningRepository == null) {
            MutableStateFlow<List<ProphetStory>>(emptyList()).asStateFlow()
        } else {
            learningRepository.observeProphetStories(includeInactive = false)
                .catch { emit(emptyList()) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        }

    // ---------- 1,000-Hadith Catalog, Search Index & Pagination ----------

    private val _catalogHadiths = MutableStateFlow(hadithCatalogRepository.getCachedOrFallback())
    private val _selectedHadithTopic = MutableStateFlow("ALL")
    val activeHadithTopic: StateFlow<String> = _selectedHadithTopic.asStateFlow()

    private val _hadithSearchQuery = MutableStateFlow("")
    val hadithSearchQuery: StateFlow<String> = _hadithSearchQuery.asStateFlow()

    private val _hadithVisibleLimit = MutableStateFlow(HadithCatalogRepository.PAGE_SIZE)
    private val _fetchedHadiths = MutableStateFlow<List<DailyHadith>>(emptyList())

    private val _filteredHadiths = MutableStateFlow<List<DailyHadith>>(hadithCatalogRepository.getCachedOrFallback())
    val hadithList: StateFlow<List<DailyHadith>> = _filteredHadiths.asStateFlow()

    val totalCatalogHadithsCount: StateFlow<Int> =
        combine(_catalogHadiths, firestoreHadiths, _fetchedHadiths) { catalog, remote, fetched ->
            if (remote.isEmpty() && fetched.isEmpty()) catalog.size
            else HadithCatalogRepository.mergeDistinct(remote + fetched + catalog).size
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            _catalogHadiths.value.size
        )

    val totalFilteredHadithsCount: StateFlow<Int> =
        _filteredHadiths.map { it.size }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), _filteredHadiths.value.size)

    val visibleHadiths: StateFlow<List<DailyHadith>> =
        combine(_filteredHadiths, _hadithVisibleLimit) { all, limit ->
            all.take(limit)
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            _filteredHadiths.value.take(HadithCatalogRepository.PAGE_SIZE)
        )

    val hasMoreHadiths: StateFlow<Boolean> =
        combine(_filteredHadiths, _hadithVisibleLimit) { all, limit ->
            limit < all.size
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)

    val hadithTopicsWithCounts: StateFlow<List<TopicCount>> =
        combine(_catalogHadiths, firestoreHadiths, _fetchedHadiths) { catalog, remote, fetched ->
            val merged = if (remote.isEmpty() && fetched.isEmpty()) {
                catalog
            } else {
                HadithCatalogRepository.mergeDistinct(remote + fetched + catalog)
            }
            hadithCatalogRepository.computeTopicsWithCounts(merged)
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            hadithCatalogRepository.computeTopicsWithCounts(_catalogHadiths.value)
        )

    private val _isLoadingHadiths = MutableStateFlow(false)
    val isLoadingHadiths: StateFlow<Boolean> = _isLoadingHadiths.asStateFlow()

    private val _savedHadithIds = MutableStateFlow<Set<String>>(emptySet())
    val savedHadithIds: StateFlow<Set<String>> = _savedHadithIds.asStateFlow()

    // ---------- Expanded 50-Story Catalog, Categories & Read Progress ----------

    private val _catalogStories = MutableStateFlow(storyCatalogRepository.getCachedOrFallback())

    val availableStories: StateFlow<List<ProphetStory>> =
        combine(firestoreStories, _catalogStories) { remote, local ->
            val merged = mutableListOf<ProphetStory>()
            val seenNames = mutableSetOf<String>()
            (remote + local).forEach { s ->
                val key = s.prophetNameEn.trim().lowercase()
                if (key.isNotBlank() && seenNames.add(key)) {
                    merged.add(s)
                }
            }
            merged
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            _catalogStories.value
        )

    private val _storyCategoryFilter = MutableStateFlow<StoryCategory?>(null)
    val storyCategoryFilter: StateFlow<StoryCategory?> = _storyCategoryFilter.asStateFlow()

    private val _storySearchQuery = MutableStateFlow("")
    val storySearchQuery: StateFlow<String> = _storySearchQuery.asStateFlow()

    private val _filteredStories = MutableStateFlow<List<ProphetStory>>(_catalogStories.value)
    val filteredStories: StateFlow<List<ProphetStory>> = _filteredStories.asStateFlow()

    private val _localReadStoryKeys = MutableStateFlow<Set<String>>(emptySet())
    val readStoryKeys: StateFlow<Set<String>> =
        (storyProgressPreferences?.readStoryKeysFlow ?: flowOf(emptySet()))
            .catch { emit(emptySet()) }
            .combine(_localReadStoryKeys) { persisted, local -> persisted + local }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val totalStoriesCount: StateFlow<Int> =
        availableStories.map { it.size }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), _catalogStories.value.size)

    val readStoriesCount: StateFlow<Int> =
        combine(availableStories, readStoryKeys) { stories, keys ->
            stories.count { keys.contains(StoryCatalogRepository.canonicalKey(it)) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

    private val _prophetStory = MutableStateFlow(IslamicKnowledgeLibrary.findProphetStory("Prophet Adam (AS)"))
    val prophetStory: StateFlow<ProphetStory?> = _prophetStory.asStateFlow()

    private val _isLoadingStory = MutableStateFlow(false)
    val isLoadingStory: StateFlow<Boolean> = _isLoadingStory.asStateFlow()

    private val _savedStoryKeys = MutableStateFlow<Set<String>>(emptySet())
    val isCurrentStorySaved: StateFlow<Boolean> =
        combine(_prophetStory, _savedStoryKeys) { story, saved ->
            story != null && saved.contains(StoryCatalogRepository.canonicalKey(story))
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)

    // AI Quiz generator state
    private val _isGeneratingQuiz = MutableStateFlow(false)
    val isGeneratingQuiz: StateFlow<Boolean> = _isGeneratingQuiz.asStateFlow()

    init {
        // Preload 1,000 Hadiths & 50 Stories safely on IO/Default dispatchers without blocking Main
        viewModelScope.launch {
            runCatching {
                val hadiths = hadithCatalogRepository.getCatalog()
                _catalogHadiths.value = hadiths
                refreshFilteredHadiths()
            }.onFailure { err ->
                if (err is CancellationException) throw err
                Log.w("AiMuftiVM", "Hadith catalog preload fallback", err)
            }
        }
        viewModelScope.launch {
            runCatching {
                val stories = storyCatalogRepository.getCatalog()
                _catalogStories.value = stories
                refreshFilteredStories()
            }.onFailure { err ->
                if (err is CancellationException) throw err
                Log.w("AiMuftiVM", "Story catalog preload fallback", err)
            }
        }
        viewModelScope.launch {
            runCatching {
                quizCatalogRepository.getCatalog()
            }.onFailure { err ->
                if (err is CancellationException) throw err
                Log.w("AiMuftiVM", "Quiz catalog preload fallback", err)
            }
        }
        // Re-filter when remote Firestore updates arrive
        viewModelScope.launch {
            combine(firestoreHadiths, _fetchedHadiths) { r, f -> r to f }
                .collect { refreshFilteredHadiths() }
        }
        viewModelScope.launch {
            firestoreStories.collect { refreshFilteredStories() }
        }
    }

    private suspend fun refreshFilteredHadiths() {
        val result = runCatching {
            hadithCatalogRepository.searchAndFilter(
                extraRemote = firestoreHadiths.value,
                extraFetched = _fetchedHadiths.value,
                topic = _selectedHadithTopic.value,
                query = _hadithSearchQuery.value
            )
        }.getOrElse { err ->
            if (err is CancellationException) throw err
            _catalogHadiths.value
        }
        _filteredHadiths.value = result
    }

    private suspend fun refreshFilteredStories() {
        val result = runCatching {
            storyCatalogRepository.filterStories(
                extraRemote = firestoreStories.value,
                category = _storyCategoryFilter.value,
                query = _storySearchQuery.value
            )
        }.getOrElse { err ->
            if (err is CancellationException) throw err
            _catalogStories.value
        }
        _filteredStories.value = result
    }

    fun setMode(mode: AiMuftiMode) {
        _activeMode.value = mode
        _errorMessage.value = null
    }

    fun attachContext(context: AiMuftiContext) {
        _pendingContext.value = context
        _activeSessionId.value = null
        _localMessages.value = emptyList()
        _followUpSuggestions.value = emptyList()
        _activeMode.value = AiMuftiMode.ASK
        _errorMessage.value = null
    }

    fun clearContext() {
        _pendingContext.value = null
    }

    fun startNewSession() {
        _activeSessionId.value = null
        _localMessages.value = emptyList()
        _followUpSuggestions.value = emptyList()
        _pendingContext.value = null
        _errorMessage.value = null
    }

    fun selectSession(sessionId: String) {
        _activeSessionId.value = sessionId
        _localMessages.value = emptyList()
        _followUpSuggestions.value = emptyList()
        _pendingContext.value = null
        _activeMode.value = AiMuftiMode.ASK
        _errorMessage.value = null
    }

    fun deleteSession(sessionId: String) {
        val repo = vaultRepository ?: return
        if (sessionId.isBlank()) return
        viewModelScope.launch {
            try {
                val res = repo.deleteAiChatSession(currentUserId, sessionId)
                if (res.isSuccess && _activeSessionId.value == sessionId) {
                    startNewSession()
                } else if (res.isFailure) {
                    _errorMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to delete chat"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (err: Throwable) {
                _errorMessage.value = err.localizedMessage ?: "Failed to delete chat"
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun sendMessage(userText: String, language: AppLanguage) {
        val trimmed = userText.trim()
        if (trimmed.isBlank() || _isSending.value) return

        viewModelScope.launch {
            _isSending.value = true
            _errorMessage.value = null
            _followUpSuggestions.value = emptyList()

            try {
                val currentContext = _pendingContext.value
                val currentHistory = messagesState.value

                // Show user message immediately for crisp chat UX
                val localUserMsg = AiChatMessage(
                    id = "local_user_${UUID.randomUUID()}",
                    userId = currentUserId,
                    sender = "user",
                    text = trimmed
                )
                _localMessages.update { it + localUserMsg }

                var sessionId = _activeSessionId.value
                if (vaultRepository != null && sessionId.isNullOrBlank()) {
                    val created = runCatching {
                        vaultRepository.createAiChatSession(
                            uid = currentUserId,
                            title = trimmed.take(60),
                            language = language.code,
                            contextSummary = currentContext?.questionText.orEmpty()
                        )
                    }.getOrNull()
                    sessionId = created?.getOrNull()
                    if (!sessionId.isNullOrBlank()) {
                        _activeSessionId.value = sessionId
                    }
                }

                if (vaultRepository != null && !sessionId.isNullOrBlank()) {
                    runCatching {
                        vaultRepository.appendAiChatMessage(currentUserId, sessionId, "user", trimmed)
                    }
                }

                // Try live Gemini Mufti first if configured; seamlessly fall back to built-in Scholarly Engine on error or offline
                val liveReply = if (aiMuftiService.isConfigured()) {
                    runCatching {
                        aiMuftiService.generateReply(
                            history = currentHistory,
                            userMessage = trimmed,
                            language = language,
                            quizContext = currentContext
                        ).getOrNull()
                    }.getOrNull()
                } else {
                    null
                }

                val finalReply: String
                val followUps: List<String>

                if (!liveReply.isNullOrBlank()) {
                    finalReply = liveReply
                    followUps = CuratedMuftiKnowledgeEngine.suggestFollowUps(trimmed, liveReply, language)
                } else {
                    val allHadiths = _catalogHadiths.value + firestoreHadiths.value
                    val allStories = availableStories.value
                    val fallback = withContext(Dispatchers.Default) {
                        CuratedMuftiKnowledgeEngine.generateAnswer(
                            userMessage = trimmed,
                            appLanguage = language,
                            quizContext = currentContext,
                            extraHadiths = allHadiths,
                            extraStories = allStories
                        )
                    }
                    finalReply = fallback.replyText
                    followUps = fallback.followUpSuggestions
                }

                val localMuftiMsg = AiChatMessage(
                    id = "local_mufti_${UUID.randomUUID()}",
                    userId = currentUserId,
                    sender = "mufti",
                    text = finalReply
                )
                _localMessages.update { it + localMuftiMsg }
                _followUpSuggestions.value = followUps
                _pendingContext.value = null

                if (vaultRepository != null && !sessionId.isNullOrBlank()) {
                    val saved = runCatching {
                        vaultRepository.appendAiChatMessage(currentUserId, sessionId, "mufti", finalReply)
                    }.getOrNull()
                    if (saved?.isSuccess == true) {
                        _localMessages.value = emptyList()
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (err: Throwable) {
                Log.e("AiMuftiVM", "Error sending message", err)
                _errorMessage.value = err.localizedMessage ?: "Unable to reach Mufti right now."
            } finally {
                _isSending.value = false
            }
        }
    }

    fun bookmarkMuftiReply(message: AiChatMessage, language: AppLanguage) {
        val key = message.id.ifBlank { message.text.hashCode().toString() }
        if (_savedMessageIds.value.contains(key)) return
        _savedMessageIds.update { it + key }
        viewModelScope.launch {
            try {
                val cleanSummary = message.text
                    .replace("### ", "")
                    .replace("## ", "")
                    .replace("**", "")
                    .trim()
                val titleSnippet = cleanSummary.lines()
                    .firstOrNull { it.length > 10 && !it.startsWith("Bismillah", ignoreCase = true) && !it.startsWith("বিসমিল্লাহ") }
                    ?.take(80)
                    ?: if (language == AppLanguage.BANGLA) "মুফতির দিকনির্দেশনা" else "Mufti Scholarly Guidance"

                val item = BookmarkItem(
                    userId = currentUserId,
                    titleEn = titleSnippet,
                    titleBn = titleSnippet,
                    contentEn = cleanSummary.take(2500),
                    contentBn = cleanSummary.take(2500),
                    referenceSource = "AI Mufti Guidance",
                    sourceType = "HADITH"
                )
                if (vaultRepository == null) {
                    onOfflineBookmark?.invoke(item)
                } else {
                    val res = vaultRepository.addBookmark(currentUserId, item)
                    if (res.isFailure) {
                        _savedMessageIds.update { it - key }
                        _errorMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to save to Vault"
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (err: Throwable) {
                _savedMessageIds.update { it - key }
                _errorMessage.value = err.localizedMessage ?: "Failed to save to Vault"
            }
        }
    }

    // ---------- Hadith Browser Controls ----------

    fun selectHadithTopic(topic: String) {
        val clean = topic.trim().ifBlank { "ALL" }
        _selectedHadithTopic.value = clean
        _hadithVisibleLimit.value = HadithCatalogRepository.PAGE_SIZE
        viewModelScope.launch {
            refreshFilteredHadiths()
        }
    }

    fun updateHadithSearch(query: String) {
        _hadithSearchQuery.value = query
        _hadithVisibleLimit.value = HadithCatalogRepository.PAGE_SIZE
        viewModelScope.launch {
            refreshFilteredHadiths()
        }
    }

    fun clearHadithFilters() {
        _selectedHadithTopic.value = "ALL"
        _hadithSearchQuery.value = ""
        _hadithVisibleLimit.value = HadithCatalogRepository.PAGE_SIZE
        viewModelScope.launch {
            refreshFilteredHadiths()
        }
    }

    fun loadNextHadithPage() {
        val total = _filteredHadiths.value.size
        val current = _hadithVisibleLimit.value
        if (current < total) {
            _hadithVisibleLimit.value = (current + HadithCatalogRepository.PAGE_SIZE).coerceAtMost(total)
        }
    }

    fun fetchHadiths(topic: String, append: Boolean = false) {
        val cleanTopic = topic.trim().ifBlank { "ALL" }
        _selectedHadithTopic.value = cleanTopic
        _hadithVisibleLimit.value = HadithCatalogRepository.PAGE_SIZE
        if (!append) _fetchedHadiths.value = emptyList()

        viewModelScope.launch {
            refreshFilteredHadiths()
            if (!aiMuftiService.isConfigured() || (!append && _filteredHadiths.value.isNotEmpty() && cleanTopic == "ALL")) {
                return@launch
            }
            if (_isLoadingHadiths.value) return@launch
            _isLoadingHadiths.value = true
            _errorMessage.value = null
            try {
                val effectiveTopic = if (cleanTopic.equals("ALL", ignoreCase = true)) {
                    "Essential Sahih Hadiths & Duas"
                } else {
                    cleanTopic
                }
                val excludeRefs = _filteredHadiths.value.take(20).map { it.referenceSource }
                val res = aiMuftiService.generateHadithCollection(
                    topic = effectiveTopic,
                    count = 6,
                    excludeRefs = excludeRefs
                )
                res.onSuccess { list ->
                    _fetchedHadiths.update { existing -> (existing + list).distinctBy { it.id } }
                    refreshFilteredHadiths()
                }.onFailure { err ->
                    if (_filteredHadiths.value.isEmpty()) {
                        _errorMessage.value = err.localizedMessage ?: "Could not fetch additional Hadiths."
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (err: Throwable) {
                if (_filteredHadiths.value.isEmpty()) {
                    _errorMessage.value = err.localizedMessage ?: "Could not fetch additional Hadiths."
                }
            } finally {
                _isLoadingHadiths.value = false
            }
        }
    }

    fun bookmarkGeneratedHadith(hadith: DailyHadith) {
        if (_savedHadithIds.value.contains(hadith.id)) return
        _savedHadithIds.update { it + hadith.id }
        viewModelScope.launch {
            try {
                val item = BookmarkItem(
                    userId = currentUserId,
                    titleEn = if (hadith.topic.isNotBlank()) "Sahih Hadith • ${hadith.topic}" else "Sahih Hadith",
                    titleBn = if (hadith.topic.isNotBlank()) "সহীহ হাদীস • ${hadith.topic}" else "সহীহ হাদীস",
                    arabicText = hadith.arabicText,
                    contentEn = buildString {
                        append(hadith.textEn)
                        if (hadith.explanationEn.isNotBlank()) {
                            append("\n\n").append(hadith.explanationEn)
                        }
                    },
                    contentBn = buildString {
                        append(hadith.textBn)
                        if (hadith.explanationBn.isNotBlank()) {
                            append("\n\n").append(hadith.explanationBn)
                        }
                    },
                    referenceSource = hadith.referenceSource,
                    sourceType = hadith.type.ifBlank { "HADITH" }
                )
                if (vaultRepository == null) {
                    onOfflineBookmark?.invoke(item)
                } else {
                    val res = vaultRepository.addBookmark(currentUserId, item)
                    if (res.isFailure) {
                        _savedHadithIds.update { it - hadith.id }
                        _errorMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to save bookmark"
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (err: Throwable) {
                _savedHadithIds.update { it - hadith.id }
                _errorMessage.value = err.localizedMessage ?: "Failed to save bookmark"
            }
        }
    }

    // ---------- Expanded Stories Controls & Progress ----------

    fun selectStoryCategory(category: StoryCategory?) {
        _storyCategoryFilter.value = category
        viewModelScope.launch {
            refreshFilteredStories()
        }
    }

    fun updateStorySearch(query: String) {
        _storySearchQuery.value = query
        viewModelScope.launch {
            refreshFilteredStories()
        }
    }

    fun selectStory(story: ProphetStory) {
        _prophetStory.value = story
        _errorMessage.value = null
    }

    fun markStoryRead(story: ProphetStory) {
        val key = StoryCatalogRepository.canonicalKey(story)
        if (_localReadStoryKeys.value.contains(key)) return
        _localReadStoryKeys.update { it + key }
        viewModelScope.launch {
            storyProgressPreferences?.markRead(key)
        }
    }

    fun toggleStoryRead(story: ProphetStory) {
        val key = StoryCatalogRepository.canonicalKey(story)
        val currentlyRead = readStoryKeys.value.contains(key)
        if (currentlyRead) {
            _localReadStoryKeys.update { it - key }
        } else {
            _localReadStoryKeys.update { it + key }
        }
        viewModelScope.launch {
            storyProgressPreferences?.toggleRead(key)
        }
    }

    fun fetchProphetStory(prophetName: String) {
        val cleanName = prophetName.trim()
        if (cleanName.isBlank() || _isLoadingStory.value) return

        viewModelScope.launch {
            _isLoadingStory.value = true
            _errorMessage.value = null
            try {
                val allStories = storyCatalogRepository.getCatalog()
                val lower = cleanName.lowercase()
                val localOrRemote = (firestoreStories.value + allStories).firstOrNull { s ->
                    s.prophetNameEn.lowercase() == lower ||
                        s.prophetNameBn.lowercase() == lower ||
                        s.prophetNameEn.lowercase().contains(lower) ||
                        s.titleEn.lowercase().contains(lower)
                } ?: IslamicKnowledgeLibrary.findProphetStory(cleanName)

                if (localOrRemote != null) {
                    _prophetStory.value = localOrRemote
                    _isLoadingStory.value = false
                    return@launch
                }

                if (!aiMuftiService.isConfigured()) {
                    _errorMessage.value = "Story not found in offline library. Try another topic or name."
                    return@launch
                }

                val res = aiMuftiService.generateProphetStory(cleanName)
                res.onSuccess { story ->
                    _prophetStory.value = story
                }.onFailure { err ->
                    _errorMessage.value = err.localizedMessage ?: "Could not load story."
                }
            } catch (e: CancellationException) {
                throw e
            } catch (err: Throwable) {
                _errorMessage.value = err.localizedMessage ?: "Could not load story."
            } finally {
                _isLoadingStory.value = false
            }
        }
    }

    fun bookmarkProphetStory(story: ProphetStory) {
        val storyKey = StoryCatalogRepository.canonicalKey(story)
        if (_savedStoryKeys.value.contains(storyKey)) return
        _savedStoryKeys.update { it + storyKey }
        viewModelScope.launch {
            try {
                val contentEn = buildString {
                    append(story.summaryEn)
                    if (story.keyLessonsEn.isNotEmpty()) {
                        append("\n\nKey Lessons:\n")
                        story.keyLessonsEn.forEach { append("- ").append(it).append('\n') }
                    }
                }.trim()
                val contentBn = buildString {
                    append(story.summaryBn)
                    if (story.keyLessonsBn.isNotEmpty()) {
                        append("\n\nমূল শিক্ষা:\n")
                        story.keyLessonsBn.forEach { append("- ").append(it).append('\n') }
                    }
                }.trim()

                val item = BookmarkItem(
                    userId = currentUserId,
                    titleEn = "${story.prophetNameEn}: ${story.titleEn}",
                    titleBn = "${story.prophetNameBn}: ${story.titleBn}",
                    contentEn = contentEn,
                    contentBn = contentBn,
                    referenceSource = story.primaryReference,
                    sourceType = "STORY"
                )
                if (vaultRepository == null) {
                    onOfflineBookmark?.invoke(item)
                } else {
                    val res = vaultRepository.addBookmark(currentUserId, item)
                    if (res.isFailure) {
                        _savedStoryKeys.update { it - storyKey }
                        _errorMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to save story"
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (err: Throwable) {
                _savedStoryKeys.update { it - storyKey }
                _errorMessage.value = err.localizedMessage ?: "Failed to save story"
            }
        }
    }

    fun generateAndStartQuiz(
        topic: String,
        questionCount: Int,
        onQuizReady: (Lesson, List<QuizQuestion>) -> Unit
    ) {
        val cleanTopic = topic.trim()
        if (cleanTopic.isBlank() || _isGeneratingQuiz.value) return

        viewModelScope.launch {
            _isGeneratingQuiz.value = true
            _errorMessage.value = null
            try {
                runCatching { quizCatalogRepository.getCatalog() }
                val fallbackQuestions = quizCatalogRepository.getQuestionsForTopic(cleanTopic, questionCount)
                    .ifEmpty { IslamicKnowledgeLibrary.getQuizQuestions(cleanTopic, questionCount) }
                val res = if (aiMuftiService.isConfigured()) {
                    runCatching {
                        aiMuftiService.generateQuizQuestions(
                            topic = cleanTopic,
                            count = questionCount
                        )
                    }.getOrElse { Result.success(fallbackQuestions) }
                } else {
                    Result.success(fallbackQuestions)
                }

                val finalQuestions = res.getOrElse { fallbackQuestions }.ifEmpty { fallbackQuestions }
                if (finalQuestions.isNotEmpty()) {
                    val virtualLesson = Lesson(
                        id = "ai_mufti_${System.currentTimeMillis()}",
                        categoryId = "ai_mufti",
                        titleEn = "Islamic Quiz: $cleanTopic",
                        titleBn = "ইসলামিক কুইজ: $cleanTopic",
                        descriptionEn = cleanTopic,
                        descriptionBn = cleanTopic,
                        levelNumber = 1L,
                        xpReward = (finalQuestions.size * 5L).coerceAtLeast(15L),
                        published = true
                    )
                    onQuizReady(virtualLesson, finalQuestions)
                } else {
                    _errorMessage.value = "Could not load quiz questions."
                }
            } catch (e: CancellationException) {
                throw e
            } catch (err: Throwable) {
                _errorMessage.value = err.localizedMessage ?: "Failed to prepare quiz."
            } finally {
                _isGeneratingQuiz.value = false
            }
        }
    }
}
