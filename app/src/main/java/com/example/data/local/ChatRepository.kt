package com.example.data.local

import com.example.data.model.ChatMessage
import com.example.data.model.ChatThread
import com.example.data.model.LexaPersona
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ChatRepository(private val dao: ChatDao) {
    fun observeThreads(): Flow<List<ChatThread>> =
        dao.observeThreads().map { list ->
            list.map { entity ->
                ChatThread(
                    id = entity.id,
                    title = entity.title,
                    persona = LexaPersona.fromKey(entity.personaKey),
                    updatedAt = entity.updatedAt
                )
            }
        }

    fun observeMessages(threadId: Long): Flow<List<ChatMessage>> =
        dao.observeMessages(threadId).map { list ->
            list.map { it.toDomain() }
        }

    suspend fun getMessagesSnapshot(threadId: Long): List<ChatMessage> =
        dao.getMessagesSnapshot(threadId).map { it.toDomain() }

    suspend fun createThread(title: String, persona: LexaPersona): Long =
        dao.insertThread(
            ChatThreadEntity(
                title = title,
                personaKey = persona.key,
                updatedAt = System.currentTimeMillis()
            )
        )

    suspend fun updateThreadMeta(threadId: Long, title: String, persona: LexaPersona) {
        dao.updateThreadMeta(
            threadId = threadId,
            title = title,
            personaKey = persona.key,
            updatedAt = System.currentTimeMillis()
        )
    }

    suspend fun updateThreadPersona(threadId: Long, persona: LexaPersona) {
        dao.updateThreadPersona(threadId, persona.key)
    }

    suspend fun touchThread(threadId: Long) {
        dao.touchThread(threadId, System.currentTimeMillis())
    }

    suspend fun deleteThread(threadId: Long) {
        dao.deleteThread(threadId)
    }

    suspend fun addMessage(
        threadId: Long,
        isFromUser: Boolean,
        text: String,
        persona: LexaPersona,
        isError: Boolean = false
    ): Long {
        val now = System.currentTimeMillis()
        val id = dao.insertMessage(
            ChatMessageEntity(
                threadId = threadId,
                isFromUser = isFromUser,
                text = text,
                timestamp = now,
                personaKey = persona.key,
                isError = isError
            )
        )
        dao.touchThread(threadId, now)
        return id
    }

    suspend fun deleteMessage(messageId: Long) {
        dao.deleteMessage(messageId)
    }

    private fun ChatMessageEntity.toDomain() = ChatMessage(
        id = id,
        threadId = threadId,
        isFromUser = isFromUser,
        text = text,
        timestamp = timestamp,
        persona = LexaPersona.fromKey(personaKey),
        isError = isError
    )
}
