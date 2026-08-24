package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.IncomingMessageEntity
import com.example.data.model.ProactiveQuestionEntity
import com.example.data.model.SecurityEventEntity
import com.example.data.model.TwinChatEntity
import com.example.data.model.UserMemoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MemoryDao {
    @Query("SELECT * FROM user_memories ORDER BY isPinned DESC, timestamp DESC")
    fun getAllMemories(): Flow<List<UserMemoryEntity>>

    @Query("SELECT * FROM user_memories WHERE category = :category ORDER BY timestamp DESC")
    fun getMemoriesByCategory(category: String): Flow<List<UserMemoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemory(memory: UserMemoryEntity): Long

    @Query("DELETE FROM user_memories WHERE id = :id")
    suspend fun deleteMemory(id: Long)

    @Query("SELECT COUNT(*) FROM user_memories")
    fun getMemoryCount(): Flow<Int>
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM incoming_messages ORDER BY timestamp DESC")
    fun getAllMessages(): Flow<List<IncomingMessageEntity>>

    @Query("SELECT * FROM incoming_messages WHERE status = 'DRAFT_NEEDS_APPROVAL' ORDER BY timestamp DESC")
    fun getPendingApprovalDrafts(): Flow<List<IncomingMessageEntity>>

    @Query("SELECT * FROM incoming_messages WHERE id = :id")
    suspend fun getMessageById(id: Long): IncomingMessageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: IncomingMessageEntity): Long

    @Update
    suspend fun updateMessage(message: IncomingMessageEntity)

    @Query("DELETE FROM incoming_messages WHERE id = :id")
    suspend fun deleteMessage(id: Long)

    @Query("DELETE FROM incoming_messages")
    suspend fun clearAllMessages()
}

@Dao
interface ProactiveQuestionDao {
    @Query("SELECT * FROM proactive_questions ORDER BY isAnswered ASC, timestamp DESC")
    fun getAllQuestions(): Flow<List<ProactiveQuestionEntity>>

    @Query("SELECT * FROM proactive_questions WHERE isAnswered = 0 ORDER BY timestamp DESC")
    fun getUnansweredQuestions(): Flow<List<ProactiveQuestionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: ProactiveQuestionEntity): Long

    @Update
    suspend fun updateQuestion(question: ProactiveQuestionEntity)

    @Query("SELECT COUNT(*) FROM proactive_questions WHERE isAnswered = 1")
    fun getAnsweredCount(): Flow<Int>
}

@Dao
interface SecurityDao {
    @Query("SELECT * FROM security_events ORDER BY timestamp DESC")
    fun getAllSecurityEvents(): Flow<List<SecurityEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSecurityEvent(event: SecurityEventEntity): Long

    @Query("SELECT COUNT(*) FROM security_events")
    fun getBlockedEventCount(): Flow<Int>
}

@Dao
interface TwinChatDao {
    @Query("SELECT * FROM twin_chats ORDER BY timestamp ASC")
    fun getAllTwinChats(): Flow<List<TwinChatEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTwinChat(chat: TwinChatEntity): Long

    @Query("DELETE FROM twin_chats")
    suspend fun clearChatHistory()
}
