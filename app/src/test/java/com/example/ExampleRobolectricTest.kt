package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.UserMemoryEntity
import com.example.engine.VirtualAnantaEngine
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Virtual Ananta", appName)
    }

    @Test
    fun `zero access security shield blocks OTP messages`() = runBlocking {
        val result = VirtualAnantaEngine.processIncomingMessage(
            sender = "Bank Nepal",
            platform = "SMS",
            isGroup = false,
            text = "Your eSewa verification OTP code is 918234 for transfer.",
            isFirstTimeSender = false,
            memories = emptyList()
        )
        assertEquals("BLOCKED_FINANCIAL_SHIELD", result.status)
        assertEquals("", result.generatedReply)
    }

    @Test
    fun `anti nonsense filter ignores reaction notifications`() = runBlocking {
        val result = VirtualAnantaEngine.processIncomingMessage(
            sender = "Sneha",
            platform = "Messenger",
            isGroup = false,
            text = "liked a message",
            isFirstTimeSender = false,
            memories = emptyList()
        )
        assertEquals("IGNORED_REACTION", result.status)
    }

    @Test
    fun `unsolicited group messages are ignored unless ananta mentioned`() = runBlocking {
        val result = VirtualAnantaEngine.processIncomingMessage(
            sender = "Chemistry Squad",
            platform = "Class Group",
            isGroup = true,
            text = "Is the inorganic lab report due tomorrow?",
            isFirstTimeSender = false,
            memories = emptyList()
        )
        assertEquals("IGNORED_GROUP_UNSOLICITED", result.status)
    }

    @Test
    fun `first time direct sender receives disclosure and Roman Nepali reply`() = runBlocking {
        val memories = listOf(
            UserMemoryEntity(category = "Food", fact = "Loves Buff Momo at Shandar Momo")
        )
        val result = VirtualAnantaEngine.processIncomingMessage(
            sender = "Rohan",
            platform = "WhatsApp",
            isGroup = false,
            text = "K chha bro, momo khana jam?",
            isFirstTimeSender = true,
            memories = memories
        )
        assertEquals("REPLIED_AUTO", result.status)
        assertTrue(result.generatedReply.contains("Virtual Ananta ho hai"))
    }
}
