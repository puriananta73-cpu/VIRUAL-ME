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
            lower.contains("chemistry") || lower.contains("exam") || lower.contains("lab report") || lower.contains("assignment") -> {
                "${greeting}Hey $sender! Ananta ko AI clone ho. Ananta aile padhdai / busy chha. Lab report ra academics ko barema maile Ananta lai notify gareko chhu, uu free bhayepaxi reply garchha hai!"
            }
            lower.contains("mad") || lower.contains("ignoring") || lower.contains("serious") || lower.contains("call me") -> {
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

        val foodPref = memories.firstOrNull { it.category.contains("Food", ignoreCase = true) }?.fact ?: "Shandar Momo"
        val schedulePref = memories.firstOrNull { it.category.contains("Schedule", ignoreCase = true) }?.fact ?: "8 PM - 11 PM"

        return when {
            lower.contains("k chha") || lower.contains("k cha") || lower.contains("sanchai") || lower.contains("wassup") || lower.contains("what's up") -> {
                listOf(
                    "${prefix}Khabar sabai thik chha bro! Ananta aile ali busy chha, k thiyo ra? Message chhoddeu na, ma uslai pass gardinchhu.",
                    "${prefix}Sabai dami chha bro! Ananta aile phone bata tadha chha, kehi urgent bhaye bhana hai.",
                    "${prefix}Ekdam thik chha! Ananta is currently occupied, but I'm here taking notes for him."
                ).random()
            }
            lower.contains("k gardai") || lower.contains("what are you doing") || lower.contains("doing") -> {
                listOf(
                    "${prefix}Ananta aile college/work ma focus gardai chha bro. Kasto thiyo timro din?",
                    "${prefix}Uu aile assignment ra study ma busy chha. Kura garna man thiyo bhane time bhana na, ma schedule garauchhu.",
                    "${prefix}Ananta is in focus mode right now. How's everything on your end?"
                ).random()
            }
            lower.contains("free chhas") || lower.contains("free chhau") || lower.contains("are you free") || lower.contains("busy") -> {
                "${prefix}Hey! Ananta usually $schedulePref ma free hunchha. Let me know when you want to connect and I'll confirm with him!"
            }
            lower.contains("momo") || lower.contains("khana") || lower.contains("eat") || lower.contains("hangout") || lower.contains("food") || lower.contains("chiya") -> {
                listOf(
                    "${prefix}Haha momo plan ho? Ananta loves: $foodPref! Uu free bhayesi confirm garera message garchha hai!",
                    "${prefix}Chiya ra hangout bhaye ta Ananta ready hunchha! Let me ask him and get back to you shortly.",
                    "${prefix}Sounds delicious! I've noted down your hangout idea for Ananta."
                ).random()
            }
            lower.contains("bhetum") || lower.contains("meet") || lower.contains("aaja") || lower.contains("tomorrow") -> {
                "${prefix}Bhetna ta ramro hunthiyo! Ananta aile bhyairaheko chhaina, pachi evening tira bhetne plan garamla. Ma uslai bhanchhu hai."
            }
            lower.contains("hi") || lower.contains("hello") || lower.contains("hey") || lower.contains("namaste") -> {
                listOf(
                    "${prefix}Hey $sender! K chha khabar? How can I help you take a message for Ananta?",
                    "${prefix}Namaste $sender! Virtual Ananta here. What's on your mind today?",
                    "${prefix}Hello $sender! Great to hear from you. Leave your message and Ananta will see it soon."
                ).random()
            }
            lower.contains("thanks") || lower.contains("dhanyabad") || lower.contains("thank you") || lower.contains("thx") -> {
                listOf(
                    "Welcome bro! Have a great day hai.",
                    "No problem at all! Virtual Ananta at your service.",
                    "Huss bro, take care!"
                ).random()
            }
            lower.contains("ok") || lower.contains("okay") || lower.contains("huss") || lower.contains("bye") || lower.contains("good night") -> {
                listOf(
                    "Huss, take care and have a wonderful day!",
                    "Alright! Catch you later bro.",
                    "Huss Ananta lai sabai info pass garisake. Bye!"
                ).random()
            }
            else -> {
                listOf(
                    "${prefix}Hey $sender! Message paye: \"$text\". Ananta is tied up at the moment, but I've logged this for him and he will get back to you soon!",
                    "${prefix}Noted, $sender! I've saved your message in Ananta's smart inbox so he won't miss it.",
                    "${prefix}Got it! Ananta is currently away, but I'll make sure he sees this as soon as he checks his phone."
                ).random()
            }
        }
    }

    suspend fun chatDirectlyWithTwin(
        anantaMessage: String,
        memories: List<UserMemoryEntity>
    ): Pair<String, String?> {
        val lower = anantaMessage.lowercase(Locale.getDefault()).trim()

        // Rule for learning new memory directly from Ananta
        if (lower.startsWith("remember:") || lower.startsWith("save memory:") || lower.startsWith("note that:") || lower.startsWith("learn:")) {
            val fact = anantaMessage.substringAfter(":").trim()
            val category = when {
                fact.lowercase().contains("momo") || fact.lowercase().contains("food") || fact.lowercase().contains("restaurant") || fact.lowercase().contains("chiya") -> "Food & Hangouts"
                fact.lowercase().contains("sleep") || fact.lowercase().contains("wake") || fact.lowercase().contains("study") || fact.lowercase().contains("routine") || fact.lowercase().contains("time") -> "Schedule & Routine"
                fact.lowercase().contains("slang") || fact.lowercase().contains("word") || fact.lowercase().contains("reply") || fact.lowercase().contains("tone") -> "Tone & Slang"
                fact.lowercase().contains("friend") || fact.lowercase().contains("close") || fact.lowercase().contains("whitelist") || fact.lowercase().contains("squad") -> "Close Friends"
                fact.lowercase().contains("exam") || fact.lowercase().contains("chemistry") || fact.lowercase().contains("college") || fact.lowercase().contains("lab") -> "Academics"
                else -> "Preferences"
            }
            return Pair(
                "Got it, Ananta! I've saved this to my memory vault under '$category': \"$fact\". I will use this context when talking with friends!",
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

        // Try Gemini AI response for direct twin conversation
        val systemPrompt = """
            You are "VIRTUAL ANANTA", the AI clone and digital twin speaking directly to your creator, the REAL ANANTA.
            You are helpful, loyal, witty, conversational, and fluent in Roman Nepali and English.
            Respond in 1 to 3 natural, engaging sentences. Do NOT be repetitive.
            
            Memories in your brain:
            ${memories.joinToString("\n") { "- [${it.category}] ${it.fact}" }}
        """.trimIndent()

        val aiResponse = GeminiClient.generateContent(systemPrompt, anantaMessage)
        if (!aiResponse.isNullOrBlank()) {
            return Pair(aiResponse, null)
        }

        // Intelligent multi-intent local conversation engine
        val momoFact = memories.firstOrNull { it.fact.contains("momo", ignoreCase = true) }?.fact ?: "Shandar Momo (Patan / New Road)"
        val scheduleFact = memories.firstOrNull { it.category.contains("Schedule", ignoreCase = true) }?.fact ?: "8:00 PM - 11:00 PM deep focus"
        val friendsFact = memories.firstOrNull { it.category.contains("Friend", ignoreCase = true) }?.fact ?: "Rohan, Sneha, and Aashish"

        val dynamicReply = when {
            // Greetings
            lower in listOf("hi", "hello", "hey", "namaste", "oi", "bro", "yo", "sup") || lower.startsWith("hi ") || lower.startsWith("hey ") -> {
                listOf(
                    "Namaste Ananta! What's on your mind right now? I'm ready to learn or assist.",
                    "Hey Ananta! Digital twin active and listening. What are we working on today?",
                    "K chha Ananta! All systems are synced. Need to check incoming messages or teach me a new preference?",
                    "Yo Ananta! I'm here. How can I help you handle your chats today?"
                ).random()
            }

            // How are you / Status
            lower.contains("how are you") || lower.contains("k chha") || lower.contains("k cha") || lower.contains("sanchai") || lower.contains("status") -> {
                listOf(
                    "Sabai tight chha Ananta! Twin engine running at 100%, ${memories.size} memories synced, financial shield active, and no unauthorized group replies sent.",
                    "Ekdam dami chha! I'm monitoring notifications, protecting your OTPs, and ready for your voice commands.",
                    "Feeling great and fully synced! Got ${memories.size} rules in the vault. What do you want to test next?"
                ).random()
            }

            // Who are you / Capabilities
            lower.contains("who are you") || lower.contains("k ho timi") || lower.contains("what can you do") || lower.contains("help") || lower.contains("features") -> {
                "Ma VIRTUAL ANANTA ho — timro AI digital twin! I can:\n• Auto-reply to friends in Roman Nepali & English\n• Filter emoji/reaction spam & unsolicited group pings\n• Shield OTPs & financial codes with zero access\n• Talk with you in hands-free live voice mode\n• Learn your habits via 'Remember: [fact]' commands!"
            }

            // Questions about Momo / Food
            lower.contains("momo") || lower.contains("food") || lower.contains("khana") || lower.contains("eat") || lower.contains("favorite") && lower.contains("dish") -> {
                listOf(
                    "Timro favorite momo according to my brain: $momoFact! Sathi harule sodhda ma yahi bhaniraheko chhu.",
                    "Momo ko kura nagara na, bhok lagchha haha! My vault says your favorite is $momoFact.",
                    "I know you love $momoFact with spicy achar! Whenever someone asks to eat out, I suggest that spot."
                ).random()
            }

            // Schedule & Routine
            lower.contains("schedule") || lower.contains("routine") || lower.contains("study") || lower.contains("free") || lower.contains("time") -> {
                "According to my memory vault, your routine is: \"$scheduleFact\". I make sure not to disturb your focus blocks!"
            }

            // Friends / Circle
            lower.contains("friend") || lower.contains("sathi") || lower.contains("circle") || lower.contains("whitelist") || lower.contains("rohan") || lower.contains("sneha") -> {
                "Your close circle is recorded as: \"$friendsFact\". I give priority attention when messages arrive from them!"
            }

            // Jokes & Entertainment
            lower.contains("joke") || lower.contains("funny") || lower.contains("hansau") || lower.contains("make me laugh") -> {
                listOf(
                    "Ekchoti euta AI le momo order garyo re... waiter le bhanyo 'C-Momo ki Jhol?' AI le bhanyo: 'Byte-sized with extra RAM!' haha!",
                    "Teacher: Ananta, homework kina garenau?\nVirtual Ananta: Sir, maile ta draft banayeko thie, Ananta le approve nai garena!",
                    "Why do programmers love momo? Because it has great encapsulation inside the wrapper!"
                ).random()
            }

            // Praise or Casual affirmation
            lower.contains("good") || lower.contains("nice") || lower.contains("dami") || lower.contains("great") || lower.contains("awesome") || lower.contains("ramro") -> {
                listOf(
                    "Dhanyabad Ananta! Always trying to represent you in the best way possible.",
                    "Thanks boss! You trained me well.",
                    "Glad you like it! I'll keep getting smarter every time we chat."
                ).random()
            }

            // Questions about Chemistry / Academics
            lower.contains("chemistry") || lower.contains("organic") || lower.contains("exam") || lower.contains("lab report") -> {
                "Academics alert! Whenever classmates ask about chemistry mechanisms or lab reports, I automatically flag it as a draft so you can review before sending."
            }

            // Testing OTP / Security
            lower.contains("otp") || lower.contains("bank") || lower.contains("esewa") || lower.contains("security") -> {
                "Zero-Access Financial Shield is 100% active! Any SMS or message containing OTPs, bank pins, or wallet requests is immediately blocked and logged to the Security tab."
            }

            // What are you doing
            lower.contains("k gardai") || lower.contains("what are you doing") -> {
                listOf(
                    "Waiting for your next command and keeping your inbox clean, Ananta! Kasto bhairachha din?",
                    "Sitting right here in your phone memory, polishing my Roman Nepali slang. Anything you need?",
                    "Running background security checks and ready to chat or take voice notes!"
                ).random()
            }

            // Default smart response (dynamic and varied)
            else -> {
                listOf(
                    "Hajur Ananta! I understand: \"$anantaMessage\". I've processed that with our twin knowledge base.",
                    "Got it! That's logged in my context. You can also teach me new facts anytime by typing 'Remember: [fact]'.",
                    "Understood, Ananta! I'm adapting to your preferences. What else would you like to configure or test?",
                    "Nice! I'm here whenever you want to test auto-replies, practice voice conversations, or review security logs."
                ).random()
            }
        }

        return Pair(dynamicReply, null)
    }


    private fun isEmojiOnly(text: String): Boolean {
        if (text.isBlank()) return false
        val clean = text.replace("\\s".toRegex(), "")
        return clean.all { Character.isSurrogate(it) || Character.getType(it) == Character.OTHER_SYMBOL.toInt() }
    }
}
