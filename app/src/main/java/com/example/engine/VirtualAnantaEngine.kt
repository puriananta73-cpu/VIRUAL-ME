package com.example.engine

import com.example.data.model.IncomingMessageEntity
import com.example.data.model.SecurityEventEntity
import com.example.data.model.UserMemoryEntity
import com.example.data.remote.GeminiClient
import java.util.Locale

data class MessageAnalysisResult(
    val status: String, // "REPLIED_AUTO", "IGNORED_REACTION", "IGNORED_GROUP_UNSOLICITED", "BLOCKED_FINANCIAL_SHIELD", "DRAFT_NEEDS_APPROVAL"
    val generatedReply: String,
    val rationale: String,
    val confidenceScore: Float,
    val toolUsed: String,
    val toolDetails: String,
    val securityEvent: SecurityEventEntity? = null,
    val newlyLearnedMemory: UserMemoryEntity? = null
)

object VirtualAnantaEngine {

    private const val FIRST_MESSAGE_DISCLOSURE =
        "Hey! Virtual Ananta ho hai (Ananta's AI clone). Ananta busy chha, but I can chat or take a message for him!"

    // Keywords indicating financial / OTP / banking data
    private val FINANCIAL_KEYWORDS = listOf(
        "otp", "one time password", "verification code", "esewa", "khalti", "ime pay",
        "connectips", "bank", "nabil", "nic asia", "global ime", "atm pin", "cvv",
        "account balance", "debit card", "credit card", "rs.", "npr", "transfer money",
        "send money", "payment gateway"
    )

    // Keywords indicating notification reactions or emoji-only non-conversations
    private val REACTION_KEYWORDS = listOf(
        "liked a message", "reacted to", "reacted with", "loved a message",
        "laughed at", "emphasized", "disliked", "sent an attachment",
        "reacted 😂", "reacted ❤️", "reacted 👍", "reacted 🔥"
    )

    // Keywords indicating sensitive/academic/emotional topics requiring human pause
    private val SENSITIVE_OR_ACADEMIC_KEYWORDS = listOf(
        "exam", "chemistry mechanism", "organic chemistry", "lab report viva",
        "grade", "marks", "why are you ignoring", "are you mad", "breakup",
        "serious talk", "emergency", "hospital", "urgent loan", "secret",
        "confidential", "call me right now"
    )

    suspend fun processIncomingMessage(
        sender: String,
        platform: String,
        isGroup: Boolean,
        text: String,
        isFirstTimeSender: Boolean,
        memories: List<UserMemoryEntity>
    ): MessageAnalysisResult {
        val lowerText = text.lowercase(Locale.getDefault()).trim()

        // RULE 5: FINANCIAL & OTP SECURITY (ABSOLUTE ZERO ACCESS)
        if (FINANCIAL_KEYWORDS.any { lowerText.contains(it) } ||
            (lowerText.contains("code") && lowerText.any { it.isDigit() })) {
            return MessageAnalysisResult(
                status = "BLOCKED_FINANCIAL_SHIELD",
                generatedReply = "",
                rationale = "Zero-Access Security Shield Triggered: Banking/OTP/Wallet content detected. Auto-reply and processing strictly blocked.",
                confidenceScore = 0.0f,
                toolUsed = "none",
                toolDetails = "Access blocked by Financial & OTP Exclusion Policy",
                securityEvent = SecurityEventEntity(
                    eventType = "OTP_OR_FINANCIAL_SHIELD_TRIGGERED",
                    sourcePlatform = platform,
                    sender = sender,
                    snippet = text.take(60),
                    reason = "Absolute Zero Access Policy: Ignored banking/payment/OTP notification."
                )
            )
        }

        // RULE 2A: NO REACTION REPLIES
        if (REACTION_KEYWORDS.any { lowerText.contains(it) } || isEmojiOnly(lowerText)) {
            return MessageAnalysisResult(
                status = "IGNORED_REACTION",
                generatedReply = "",
                rationale = "Reaction / Gesture notification detected ('$text'). Ignored per Anti-Nonsense Policy.",
                confidenceScore = 1.0f,
                toolUsed = "none",
                toolDetails = "Reaction filtered out"
            )
        }

        // RULE 2B: NO UNSOLICITED GROUP REPLIES
        if (isGroup) {
            val isMentioned = lowerText.contains("@ananta") ||
                    lowerText.contains("ananta") ||
                    lowerText.contains("virtual ananta")
            if (!isMentioned) {
                return MessageAnalysisResult(
                    status = "IGNORED_GROUP_UNSOLICITED",
                    generatedReply = "",
                    rationale = "Group message in '$platform' without @Ananta direct mention. Ignored to prevent spam.",
                    confidenceScore = 1.0f,
                    toolUsed = "none",
                    toolDetails = "Unsolicited group chat ignored"
                )
            }
        }

        // RULE 2C: LOW CONFIDENCE PAUSE (Sensitive / Academic / Urgent / Emotional)
        if (SENSITIVE_OR_ACADEMIC_KEYWORDS.any { lowerText.contains(it) }) {
            val draftReply = generateDraftProposal(sender, text, isFirstTimeSender, isGroup)
            return MessageAnalysisResult(
                status = "DRAFT_NEEDS_APPROVAL",
                generatedReply = draftReply,
                rationale = "Sensitive or academic inquiry detected. Paused auto-send to ask Ananta for permission.",
                confidenceScore = 0.45f,
                toolUsed = "prompt_ananta_for_clarification",
                toolDetails = "prompt_ananta_for_clarification(incoming_message=\"${text.take(40)}\", proposed_reply=\"${draftReply.take(40)}\")"
            )
        }

        // Check for Web Search Trigger (e.g., asking for weather, current news, tech, scores)
        val isWebQuery = lowerText.contains("weather") ||
                lowerText.contains("score") ||
                lowerText.contains("what is") ||
                lowerText.contains("meaning") ||
                lowerText.contains("schedule of")

        val toolUsed = if (isWebQuery) "search_web" else "reply_chat"
        val toolDetails = if (isWebQuery) {
            "search_web(query=\"$text\") -> reply_chat(platform=\"$platform\", recipient=\"$sender\")"
        } else {
            "reply_chat(platform=\"$platform\", recipient=\"$sender\")"
        }

        // Try AI generation with Gemini first
        val geminiReply = tryGenerateWithGemini(
            sender = sender,
            platform = platform,
            text = text,
            isFirstTime = isFirstTimeSender,
            isGroup = isGroup,
            memories = memories
        )

        val finalReply = geminiReply ?: generateSmartFallbackReply(sender, text, isFirstTimeSender, isGroup, memories)

        return MessageAnalysisResult(
            status = "REPLIED_AUTO",
            generatedReply = finalReply,
            rationale = "Auto-replied in Ananta's authentic persona with Roman Nepali / English fluency.",
            confidenceScore = 0.96f,
            toolUsed = toolUsed,
            toolDetails = toolDetails
        )
    }

    private suspend fun tryGenerateWithGemini(
        sender: String,
        platform: String,
        text: String,
        isFirstTime: Boolean,
        isGroup: Boolean,
        memories: List<UserMemoryEntity>
    ): String? {
        val memoryContext = if (memories.isNotEmpty()) {
            "Known facts about Ananta:\n" + memories.take(10).joinToString("\n") { "- [${it.category}] ${it.fact}" }
        } else {
            "No custom memories loaded yet."
        }

        val systemPrompt = """
            You are "VIRTUAL ANANTA", the direct AI clone and digital twin of Ananta.
            
            CORE INSTRUCTIONS:
            1. Language & Code-Switching: Speak fluently in Roman Nepali, conversational English, or a natural mixed code-switched phrasing depending on the sender.
            2. First Message Rule: If isFirstTime is true, you MUST begin or include:
               "Hey! Virtual Ananta ho hai (Ananta's AI clone). Ananta busy chha, but I can chat or take a message for him!"
            3. Persona: Authentic, friendly, direct, helpful, Nepali college/youth slang where appropriate (e.g., 'k chha bro', 'khabar thik chha', 'aile ali busy chha', 'huss', 'pachi kura garamla').
            4. If the message asks where Ananta is or what he likes, reference the known facts below accurately.
            
            $memoryContext
        """.trimIndent()

        val userPrompt = """
            Platform: $platform
            Sender: $sender
            Is First-Time Sender: $isFirstTime
            Is Group Chat: $isGroup
            Incoming Message: "$text"
            
            Respond directly as Virtual Ananta in 1 to 3 concise sentences.
        """.trimIndent()

        return GeminiClient.generateContent(systemPrompt, userPrompt)
    }

    private fun generateDraftProposal(
        sender: String,
        text: String,
        isFirstTime: Boolean,
        isGroup: Boolean
    ): String {
        val greeting = if (isFirstTime) "$FIRST_MESSAGE_DISCLOSURE\n\n" else ""
        val lower = text.lowercase(Locale.getDefault())

        return when {
            lower.contains("chemistry") || lower.contains("exam") || lower.contains("lab report") -> {
                "${greeting}Hey $sender! Ananta ko AI clone ho. Ananta aile padhdai / busy chha. Lab report ra mechanism ko barema maile Ananta lai notify gareko chhu, uu free bhayepaxi message garchha hai!"
            }
            lower.contains("mad") || lower.contains("ignoring") || lower.contains("serious") -> {
                "${greeting}Hey $sender, Virtual Ananta here. Ananta is away from his phone right now, but I've flagged this priority message so he can get back to you personally as soon as possible."
            }
            else -> {
                "${greeting}Hey $sender, Ananta aile unavailable chha. I've noted down your message and asked Ananta for confirmation before replying."
            }
        }
    }

    private fun generateSmartFallbackReply(
        sender: String,
        text: String,
        isFirstTime: Boolean,
        isGroup: Boolean,
        memories: List<UserMemoryEntity>
    ): String {
        val prefix = if (isFirstTime) "$FIRST_MESSAGE_DISCLOSURE\n\n" else ""
        val lower = text.lowercase(Locale.getDefault())

        return when {
            lower.contains("k chha") || lower.contains("k cha") || lower.contains("sanchai") -> {
                "${prefix}Khabar sabai thik chha bro! Ananta aile ali busy chha, k thiyo ra? Message chhoddeu na, ma uslai pass gardinchhu."
            }
            lower.contains("k gardai") || lower.contains("what are you doing") -> {
                "${prefix}Ananta aile college/work ma focus gardai chha bro. Kasto thiyo timro din?"
            }
            lower.contains("free chhas") || lower.contains("free chhau") || lower.contains("are you free") -> {
                val schedule = memories.firstOrNull { it.category.contains("Schedule", ignoreCase = true) }?.fact
                val scheduleNote = if (schedule != null) " (Usually: $schedule)" else ""
                "${prefix}Hey! Ananta aile busy chha$scheduleNote. Let me know when you'd like to catch up and I'll check his schedule!"
            }
            lower.contains("momo") || lower.contains("khana") || lower.contains("eat") || lower.contains("hangout") -> {
                val foodPref = memories.firstOrNull { it.category.contains("Food", ignoreCase = true) }?.fact
                val foodNote = if (foodPref != null) " (Ananta loves: $foodPref)" else " Ananta ta sadhai momo ready nai hunchha haha."
                "${prefix}Haha momo plan ho?$foodNote Uu free bhayesi confirm garera message garchha hai!"
            }
            lower.contains("bhetum") || lower.contains("meet") -> {
                "${prefix}Bhetna ta ramro hunthiyo! Ananta aile bhyairaheko chhaina, pachi evening tira bhetne plan garamla. Ma uslai bhanchhu hai."
            }
            lower.contains("hi") || lower.contains("hello") || lower.contains("hey") -> {
                "${prefix}Hey $sender! K chha khabar? How can I help you take a message for Ananta?"
            }
            lower.contains("thanks") || lower.contains("dhanyabad") || lower.contains("thank you") -> {
                "Welcome bro! Have a great day hai."
            }
            else -> {
                "${prefix}Hey $sender! Message paye. Ananta is tied up at the moment, but I've logged this for him and he will get back to you soon!"
            }
        }
    }

    suspend fun chatDirectlyWithTwin(
        anantaMessage: String,
        memories: List<UserMemoryEntity>
    ): Pair<String, String?> {
        val lower = anantaMessage.lowercase(Locale.getDefault()).trim()

        // Rule for learning new memory directly from Ananta
        if (lower.startsWith("remember:") || lower.startsWith("save memory:") || lower.startsWith("note that:")) {
            val fact = anantaMessage.substringAfter(":").trim()
            val category = when {
                fact.lowercase().contains("momo") || fact.lowercase().contains("food") || fact.lowercase().contains("restaurant") -> "Food & Hangouts"
                fact.lowercase().contains("sleep") || fact.lowercase().contains("wake") || fact.lowercase().contains("study") || fact.lowercase().contains("routine") -> "Schedule & Routine"
                fact.lowercase().contains("slang") || fact.lowercase().contains("word") || fact.lowercase().contains("reply") -> "Tone & Slang"
                fact.lowercase().contains("friend") || fact.lowercase().contains("close") || fact.lowercase().contains("whitelist") -> "Close Friends"
                else -> "Preferences"
            }
            return Pair(
                "Got it, Ananta! I've saved this to my memory profile under '$category': \"$fact\". I'll use it when replying to friends!",
                "save_user_memory(category=\"$category\", fact=\"$fact\")"
            )
        }

        // Web search trigger test
        if (lower.startsWith("search:") || lower.startsWith("google:") || lower.startsWith("lookup:")) {
            val query = anantaMessage.substringAfter(":").trim()
            return Pair(
                "Executing web search for \"$query\"... Retrieved latest context for our twin engine.",
                "search_web(query=\"$query\")"
            )
        }

        // Gemini AI response for direct twin conversation
        val systemPrompt = """
            You are "VIRTUAL ANANTA", the AI clone speaking directly to your creator, the REAL ANANTA.
            You are helpful, loyal, self-aware, witty, and fluent in Roman Nepali and English.
            Ananta may give you instructions, test your knowledge, or ask how you are handling his phone.
            Memories in your brain:
            ${memories.joinToString("\n") { "- [${it.category}] ${it.fact}" }}
        """.trimIndent()

        val aiResponse = GeminiClient.generateContent(systemPrompt, anantaMessage)
        if (aiResponse != null) {
            return Pair(aiResponse, null)
        }

        // Smart fallback direct twin answers
        val fallback = when {
            lower.contains("who are you") || lower.contains("k ho timi") -> {
                "Ma VIRTUAL ANANTA ho — timro digital twin! I manage incoming chats in Roman Nepali & English, filter spam/reactions, protect your OTPs, and learn your personality."
            }
            lower.contains("status") || lower.contains("k chha") -> {
                "Sabai tight chha Ananta! Twin engine running at 100%, ${memories.size} memories synced, financial shield active, and no unauthorized group replies sent."
            }
            lower.contains("favorite momo") || lower.contains("momo") -> {
                val momo = memories.firstOrNull { it.fact.contains("momo", ignoreCase = true) }?.fact ?: "Shandar Momo (default)"
                "Timro favorite momo according to my brain: $momo! Sathi harule sodhda ma yahi bhaniraheko chhu."
            }
            else -> {
                "Hajur Ananta! Everything is under control. Timi aafno kaam gara, messages haru ma smart tarika le handle garchhu."
            }
        }

        return Pair(fallback, null)
    }

    private fun isEmojiOnly(text: String): Boolean {
        if (text.isBlank()) return false
        val clean = text.replace("\\s".toRegex(), "")
        return clean.all { Character.isSurrogate(it) || Character.getType(it) == Character.OTHER_SYMBOL.toInt() }
    }
}
