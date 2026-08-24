package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.IncomingMessageEntity
import com.example.data.model.ProactiveQuestionEntity
import com.example.data.model.SecurityEventEntity
import com.example.data.model.TwinChatEntity
import com.example.data.model.UserMemoryEntity
import com.example.data.repository.VirtualAnantaRepository
import com.example.voice.VoiceManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class AppNavTab(val title: String) {
    TWIN_HUB("Twin Hub"),
    SMART_INBOX("Smart Inbox"),
    PERSONALITY_VAULT("Personality"),
    SECURITY_SHIELD("Security"),
    SETTINGS("Settings")
}

data class UiNotification(
    val title: String,
    val message: String,
    val isSuccess: Boolean = true
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: VirtualAnantaRepository
    val voiceManager: VoiceManager = VoiceManager(application)

    init {
        val db = AppDatabase.getDatabase(application)
        repository = VirtualAnantaRepository(db)
        startRandomProactiveTimer()
    }

    val allMemories: StateFlow<List<UserMemoryEntity>> = repository.allMemories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMessages: StateFlow<List<IncomingMessageEntity>> = repository.allMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingDrafts: StateFlow<List<IncomingMessageEntity>> = repository.pendingDrafts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allQuestions: StateFlow<List<ProactiveQuestionEntity>> = repository.allQuestions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unansweredQuestions: StateFlow<List<ProactiveQuestionEntity>> = repository.unansweredQuestions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val securityEvents: StateFlow<List<SecurityEventEntity>> = repository.securityEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val twinChats: StateFlow<List<TwinChatEntity>> = repository.twinChats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val memoryCount: StateFlow<Int> = repository.memoryCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val securityBlockedCount: StateFlow<Int> = repository.securityBlockedCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _currentTab = MutableStateFlow(AppNavTab.TWIN_HUB)
    val currentTab: StateFlow<AppNavTab> = _currentTab.asStateFlow()

    private val _isSimulating = MutableStateFlow(false)
    val isSimulating: StateFlow<Boolean> = _isSimulating.asStateFlow()

    private val _notification = MutableStateFlow<UiNotification?>(null)
    val notification: StateFlow<UiNotification?> = _notification.asStateFlow()

    // Live Voice Mode State
    private val _isLiveVoiceModalOpen = MutableStateFlow(false)
    val isLiveVoiceModalOpen: StateFlow<Boolean> = _isLiveVoiceModalOpen.asStateFlow()

    private val _lastAiVoiceReply = MutableStateFlow<String>("")
    val lastAiVoiceReply: StateFlow<String> = _lastAiVoiceReply.asStateFlow()

    // Active Proactive Inquiry Prompt Popup (Triggered at random times or on demand)
    private val _activeProactivePrompt = MutableStateFlow<ProactiveQuestionEntity?>(null)
    val activeProactivePrompt: StateFlow<ProactiveQuestionEntity?> = _activeProactivePrompt.asStateFlow()

    private val _autoRandomPromptsEnabled = MutableStateFlow(true)
    val autoRandomPromptsEnabled: StateFlow<Boolean> = _autoRandomPromptsEnabled.asStateFlow()

    private var randomTimerJob: Job? = null

    private fun startRandomProactiveTimer() {
        randomTimerJob?.cancel()
        randomTimerJob = viewModelScope.launch {
            while (true) {
                // Check every 45 to 90 seconds for simulated random idle time proactive inquiries
                val delayMs = Random.nextLong(45_000, 90_000)
                delay(delayMs)

                if (_autoRandomPromptsEnabled.value && _activeProactivePrompt.value == null && !_isLiveVoiceModalOpen.value) {
                    val unanswered = unansweredQuestions.first()
                    if (unanswered.isNotEmpty()) {
                        val randomQ = unanswered.random()
                        triggerProactiveInquiryWithVoice(randomQ)
                    }
                }
            }
        }
    }

    fun setAutoRandomPrompts(enabled: Boolean) {
        _autoRandomPromptsEnabled.value = enabled
        if (enabled) {
            startRandomProactiveTimer()
        } else {
            randomTimerJob?.cancel()
        }
    }

    fun triggerProactiveInquiryWithVoice(question: ProactiveQuestionEntity? = null) {
        viewModelScope.launch {
            val targetQuestion = question ?: unansweredQuestions.first().firstOrNull()
            if (targetQuestion != null) {
                _activeProactivePrompt.value = targetQuestion
                // Voice speak the question with Gemini tone
                val speechPrompt = "Hey Ananta! Quick question: ${targetQuestion.questionPrompt}"
                voiceManager.speak(speechPrompt)
            } else {
                _notification.value = UiNotification(
                    title = "All Caught Up!",
                    message = "Virtual Ananta has learned all currently queued questions."
                )
            }
        }
    }

    fun dismissProactivePrompt() {
        voiceManager.stopSpeaking()
        _activeProactivePrompt.value = null
    }

    fun answerProactivePromptByVoice(answerText: String) {
        val q = _activeProactivePrompt.value ?: return
        answerQuestion(q.id, answerText)
        _activeProactivePrompt.value = null
        val confirmation = "Thanks Ananta! Got it: $answerText. I've stored this in your memory vault."
        voiceManager.speak(confirmation)
    }

    fun openLiveVoiceModal() {
        _isLiveVoiceModalOpen.value = true
        _lastAiVoiceReply.value = "Namaste Ananta! Speak freely, I am listening and ready to assist."
        voiceManager.speak("Namaste Ananta! I am listening.") {
            // Auto start listening once greeting finishes
            startListeningForUserVoice()
        }
    }

    fun closeLiveVoiceModal() {
        _isLiveVoiceModalOpen.value = false
        voiceManager.stopSpeaking()
        voiceManager.stopListening()
    }

    fun startListeningForUserVoice() {
        voiceManager.startListening { transcribedText ->
            if (transcribedText.isNotBlank()) {
                handleUserSpokenVoiceInput(transcribedText)
            }
        }
    }

    fun handleUserSpokenVoiceInput(transcript: String) {
        viewModelScope.launch {
            // Send as chat to twin and get twin response
            val twinResponse = repository.sendTwinChat(transcript)
            _lastAiVoiceReply.value = twinResponse.content

            // Voice speak response back in Gemini tone
            voiceManager.speak(twinResponse.content)
        }
    }

    fun speakText(text: String) {
        voiceManager.speak(text)
    }

    fun stopSpeaking() {
        voiceManager.stopSpeaking()
    }

    fun selectTab(tab: AppNavTab) {
        _currentTab.value = tab
    }

    fun clearNotification() {
        _notification.value = null
    }

    fun simulateMessage(
        sender: String,
        platform: String,
        isGroup: Boolean,
        text: String,
        isFirstTime: Boolean
    ) {
        if (text.isBlank()) return
        viewModelScope.launch {
            _isSimulating.value = true
            try {
                val result = repository.simulateIncomingMessage(
                    sender = sender,
                    platform = platform,
                    isGroup = isGroup,
                    rawText = text,
                    isFirstTime = isFirstTime
                )
                _notification.value = UiNotification(
                    title = "Message Processed",
                    message = "Status: ${result.status} (${result.senderPlatform})"
                )
            } finally {
                _isSimulating.value = false
            }
        }
    }

    fun approveDraft(messageId: Long, customReply: String? = null) {
        viewModelScope.launch {
            repository.approveDraft(messageId, customReply)
            _notification.value = UiNotification(
                title = "Draft Approved",
                message = "Reply sent to sender via tool execution."
            )
        }
    }

    fun rejectDraft(messageId: Long) {
        viewModelScope.launch {
            repository.rejectDraft(messageId)
            _notification.value = UiNotification(
                title = "Draft Dismissed",
                message = "Draft cancelled. No message sent.",
                isSuccess = false
            )
        }
    }

    fun answerQuestion(questionId: Long, answer: String) {
        if (answer.isBlank()) return
        viewModelScope.launch {
            repository.answerProactiveQuestion(questionId, answer)
            _notification.value = UiNotification(
                title = "Brain Updated",
                message = "Virtual Ananta learned new preference from Ananta!"
            )
        }
    }

    fun addMemory(category: String, fact: String, isPinned: Boolean) {
        if (fact.isBlank()) return
        viewModelScope.launch {
            repository.addMemory(category, fact, isPinned)
            _notification.value = UiNotification(
                title = "Memory Added",
                message = "Saved to knowledge vault under '$category'."
            )
        }
    }

    fun deleteMemory(id: Long) {
        viewModelScope.launch {
            repository.deleteMemory(id)
        }
    }

    fun sendTwinChat(message: String, speakReply: Boolean = false) {
        if (message.isBlank()) return
        viewModelScope.launch {
            val response = repository.sendTwinChat(message)
            if (speakReply) {
                voiceManager.speak(response.content)
            }
        }
    }

    fun clearMessageHistory() {
        viewModelScope.launch {
            repository.clearMessages()
            _notification.value = UiNotification(
                title = "Inbox Cleared",
                message = "Simulated message stream reset."
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        randomTimerJob?.cancel()
        voiceManager.shutdown()
    }
}

