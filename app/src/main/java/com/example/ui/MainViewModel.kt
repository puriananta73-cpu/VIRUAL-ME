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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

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

    init {
        val db = AppDatabase.getDatabase(application)
        repository = VirtualAnantaRepository(db)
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

    fun sendTwinChat(message: String) {
        if (message.isBlank()) return
        viewModelScope.launch {
            repository.sendTwinChat(message)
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
}
