package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_memories")
data class UserMemoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val category: String, // "Food & Hangouts", "Schedule & Routine", "Tone & Slang", "Close Friends", "Academics", "Preferences"
    val fact: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isPinned: Boolean = false
)

@Entity(tableName = "incoming_messages")
data class IncomingMessageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val senderName: String,
    val senderPlatform: String, // "WhatsApp", "Messenger", "SMS", "Instagram", "Class Group"
    val isGroupChat: Boolean = false,
    val isReactionOrEmoji: Boolean = false,
    val isOtpOrFinancial: Boolean = false,
    val rawContent: String,
    val status: String, // "REPLIED_AUTO", "IGNORED_REACTION", "IGNORED_GROUP_UNSOLICITED", "BLOCKED_FINANCIAL_SHIELD", "DRAFT_NEEDS_APPROVAL", "APPROVED_BY_ANANTA", "REJECTED_BY_ANANTA"
    val generatedReply: String = "",
    val rationale: String = "",
    val confidenceScore: Float = 1.0f,
    val toolUsed: String = "reply_chat", // "reply_chat", "search_web", "prompt_ananta_for_clarification", "save_user_memory", "none"
    val toolDetails: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isFirstTimeSender: Boolean = true
)

@Entity(tableName = "proactive_questions")
data class ProactiveQuestionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val questionPrompt: String,
    val questionCategory: String,
    val suggestedAnswers: String, // Pipe-separated suggestions e.g. "Shandar Momo|Bota Momo|Local Newari Khaja"
    val anantaAnswer: String = "",
    val isAnswered: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "security_events")
data class SecurityEventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val eventType: String, // "OTP_ATTEMPT_BLOCKED", "BANKING_SHIELD_TRIGGERED", "WALLET_QUERY_REJECTED"
    val sourcePlatform: String,
    val sender: String,
    val snippet: String,
    val reason: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "twin_chats")
data class TwinChatEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val senderRole: String, // "ANANTA" or "VIRTUAL_ANANTA"
    val content: String,
    val toolName: String = "",
    val toolData: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class ToolExecution(
    val toolName: String,
    val parameters: Map<String, String>,
    val executionSummary: String
)
