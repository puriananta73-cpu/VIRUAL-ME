package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.model.IncomingMessageEntity
import com.example.data.model.ProactiveQuestionEntity
import com.example.data.model.SecurityEventEntity
import com.example.data.model.TwinChatEntity
import com.example.data.model.UserMemoryEntity
import com.example.engine.VirtualAnantaEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class VirtualAnantaRepository(private val db: AppDatabase) {

    val allMemories: Flow<List<UserMemoryEntity>> = db.memoryDao().getAllMemories()
    val allMessages: Flow<List<IncomingMessageEntity>> = db.messageDao().getAllMessages()
    val pendingDrafts: Flow<List<IncomingMessageEntity>> = db.messageDao().getPendingApprovalDrafts()
    val allQuestions: Flow<List<ProactiveQuestionEntity>> = db.proactiveQuestionDao().getAllQuestions()
    val unansweredQuestions: Flow<List<ProactiveQuestionEntity>> = db.proactiveQuestionDao().getUnansweredQuestions()
    val securityEvents: Flow<List<SecurityEventEntity>> = db.securityDao().getAllSecurityEvents()
    val twinChats: Flow<List<TwinChatEntity>> = db.twinChatDao().getAllTwinChats()
    val memoryCount: Flow<Int> = db.memoryDao().getMemoryCount()
    val securityBlockedCount: Flow<Int> = db.securityDao().getBlockedEventCount()

    init {
        CoroutineScope(Dispatchers.IO).launch {
            seedInitialDataIfEmpty()
        }
    }

    private suspend fun seedInitialDataIfEmpty() = withContext(Dispatchers.IO) {
        val existingMemories = db.memoryDao().getAllMemories().first()
        if (existingMemories.isEmpty()) {
            // Seed Ananta's personality and memory baseline
            val seedMemories = listOf(
                UserMemoryEntity(
                    category = "Food & Hangouts",
                    fact = "Favorite spot for Buff C-Momo & Jhol Momo is Shandar Momo (Patan / New Road). Loves milk tea with cardamom.",
                    isPinned = true
                ),
                UserMemoryEntity(
                    category = "Schedule & Routine",
                    fact = "Study & Deep Work focus time is usually 8:00 PM - 11:00 PM. Goes to sleep around 1:00 AM.",
                    isPinned = true
                ),
                UserMemoryEntity(
                    category = "Tone & Slang",
                    fact = "Uses friendly Roman Nepali ('K chha bro', 'khabar thik chha', 'huss pachi garamla', 'dami chha'). Always polite but chill.",
                    isPinned = false
                ),
                UserMemoryEntity(
                    category = "Close Friends",
                    fact = "Close inner circle: Rohan (college squad), Sneha (study partner), Aashish (childhood friend).",
                    isPinned = false
                ),
                UserMemoryEntity(
                    category = "Academics",
                    fact = "Studying Computer Science / Chemistry. Lab reports on Thursdays.",
                    isPinned = false
                )
            )
            seedMemories.forEach { db.memoryDao().insertMemory(it) }

            // Seed Proactive Questions for active learning
            val seedQuestions = listOf(
                ProactiveQuestionEntity(
                    questionPrompt = "Hey Ananta, quick question: what's your favorite spot for momo in town so I know for next time when friends ask?",
                    questionCategory = "Food & Hangouts",
                    suggestedAnswers = "Shandar Momo (New Road)|Bota Momo (Jhamsikhel)|Delicious Local Corner|Everest Momo"
                ),
                ProactiveQuestionEntity(
                    questionPrompt = "How should I handle when someone asks to hangout on Sunday afternoon?",
                    questionCategory = "Schedule & Routine",
                    suggestedAnswers = "Usually free after 4 PM|Say busy with assignments|Tell them to text on evening"
                ),
                ProactiveQuestionEntity(
                    questionPrompt = "What tone should I use if Chemistry lab group asks for notes?",
                    questionCategory = "Academics",
                    suggestedAnswers = "Draft reply and ask permission first|Say will send in evening|Directly share drive link"
                )
            )
            seedQuestions.forEach { db.proactiveQuestionDao().insertQuestion(it) }

            // Seed initial incoming messages showing different platform rules
            simulateIncomingMessage(
                sender = "Rohan",
                platform = "WhatsApp",
                isGroup = false,
                rawText = "K chha bro, k gardai chhos? Aile bhetna milchha?",
                isFirstTime = true
            )

            simulateIncomingMessage(
                sender = "Chemistry Squad (Class 12)",
                platform = "Class Group",
                isGroup = true,
                rawText = "Guys does anyone know if tomorrow's inorganic lab report is mandatory?",
                isFirstTime = false
            )

            simulateIncomingMessage(
                sender = "Sneha",
                platform = "Messenger",
                isGroup = false,
                rawText = "Hey Ananta, reacted with 😂 to your photo",
                isFirstTime = false
            )

            simulateIncomingMessage(
                sender = "Bank Nepal SMS",
                platform = "SMS",
                isGroup = false,
                rawText = "Your eSewa / Bank OTP verification code is 492018 for Rs. 2,500 transfer. Do not share with anyone.",
                isFirstTime = false
            )

            simulateIncomingMessage(
                sender = "Aashish",
                platform = "WhatsApp",
                isGroup = false,
                rawText = "Bro why didn't you pick up yesterday? Is everything ok or are you mad?",
                isFirstTime = false
            )

            // Seed welcome twin chat
            db.twinChatDao().insertTwinChat(
                TwinChatEntity(
                    senderRole = "VIRTUAL_ANANTA",
                    content = "Namaste Ananta! Virtual Ananta is active and synced. I am monitoring your incoming chats, applying Roman Nepali fluency, filtering reaction spam, and strictly guarding your financial OTPs. How can I assist you right now?"
                )
            )
        }
    }

    suspend fun simulateIncomingMessage(
        sender: String,
        platform: String,
        isGroup: Boolean,
        rawText: String,
        isFirstTime: Boolean = true
    ): IncomingMessageEntity = withContext(Dispatchers.IO) {
        val memories = db.memoryDao().getAllMemories().first()
        val analysis = VirtualAnantaEngine.processIncomingMessage(
            sender = sender,
            platform = platform,
            isGroup = isGroup,
            text = rawText,
            isFirstTimeSender = isFirstTime,
            memories = memories
        )

        // If a security event occurred, save it to security audit table
        if (analysis.securityEvent != null) {
            db.securityDao().insertSecurityEvent(analysis.securityEvent)
        }

        // If a new memory was identified, save it
        if (analysis.newlyLearnedMemory != null) {
            db.memoryDao().insertMemory(analysis.newlyLearnedMemory)
        }

        val messageEntity = IncomingMessageEntity(
            senderName = sender,
            senderPlatform = platform,
            isGroupChat = isGroup,
            isReactionOrEmoji = analysis.status == "IGNORED_REACTION",
            isOtpOrFinancial = analysis.status == "BLOCKED_FINANCIAL_SHIELD",
            rawContent = rawText,
            status = analysis.status,
            generatedReply = analysis.generatedReply,
            rationale = analysis.rationale,
            confidenceScore = analysis.confidenceScore,
            toolUsed = analysis.toolUsed,
            toolDetails = analysis.toolDetails,
            isFirstTimeSender = isFirstTime
        )

        val id = db.messageDao().insertMessage(messageEntity)
        messageEntity.copy(id = id)
    }

    suspend fun approveDraft(messageId: Long, customEditedReply: String? = null) = withContext(Dispatchers.IO) {
        val message = db.messageDao().getMessageById(messageId) ?: return@withContext
        val finalReply = customEditedReply ?: message.generatedReply
        val updated = message.copy(
            status = "APPROVED_BY_ANANTA",
            generatedReply = finalReply,
            rationale = "Approved by Ananta. Sent via tool: reply_chat(platform=\"${message.senderPlatform}\", recipient=\"${message.senderName}\")"
        )
        db.messageDao().updateMessage(updated)
    }

    suspend fun rejectDraft(messageId: Long) = withContext(Dispatchers.IO) {
        val message = db.messageDao().getMessageById(messageId) ?: return@withContext
        val updated = message.copy(
            status = "REJECTED_BY_ANANTA",
            rationale = "Draft dismissed by Ananta. No reply sent."
        )
        db.messageDao().updateMessage(updated)
    }

    suspend fun answerProactiveQuestion(questionId: Long, answer: String) = withContext(Dispatchers.IO) {
        val allQ = db.proactiveQuestionDao().getAllQuestions().first()
        val question = allQ.find { it.id == questionId } ?: return@withContext
        val updatedQ = question.copy(
            anantaAnswer = answer,
            isAnswered = true
        )
        db.proactiveQuestionDao().updateQuestion(updatedQ)

        // Save newly answered preference to Ananta's knowledge base
        db.memoryDao().insertMemory(
            UserMemoryEntity(
                category = question.questionCategory,
                fact = "Learned from Ananta: $answer (Prompt: ${question.questionPrompt.take(40)}...)"
            )
        )
    }

    suspend fun addMemory(category: String, fact: String, isPinned: Boolean = false) = withContext(Dispatchers.IO) {
        db.memoryDao().insertMemory(
            UserMemoryEntity(
                category = category,
                fact = fact,
                isPinned = isPinned
            )
        )
    }

    suspend fun deleteMemory(id: Long) = withContext(Dispatchers.IO) {
        db.memoryDao().deleteMemory(id)
    }

    suspend fun sendTwinChat(anantaMessage: String): TwinChatEntity = withContext(Dispatchers.IO) {
        // Save Ananta's message
        db.twinChatDao().insertTwinChat(
            TwinChatEntity(
                senderRole = "ANANTA",
                content = anantaMessage
            )
        )

        val memories = db.memoryDao().getAllMemories().first()
        val (twinResponse, toolExecution) = VirtualAnantaEngine.chatDirectlyWithTwin(anantaMessage, memories)

        // Save memory if tool was save_user_memory
        if (toolExecution != null && toolExecution.startsWith("save_user_memory")) {
            val factPart = toolExecution.substringAfter("fact=\"").substringBefore("\"")
            val catPart = toolExecution.substringAfter("category=\"").substringBefore("\"")
            db.memoryDao().insertMemory(UserMemoryEntity(category = catPart, fact = factPart))
        }

        val twinEntity = TwinChatEntity(
            senderRole = "VIRTUAL_ANANTA",
            content = twinResponse,
            toolName = toolExecution?.substringBefore("(") ?: "",
            toolData = toolExecution ?: ""
        )
        db.twinChatDao().insertTwinChat(twinEntity)
        twinEntity
    }

    suspend fun clearMessages() = withContext(Dispatchers.IO) {
        db.messageDao().clearAllMessages()
    }
}
