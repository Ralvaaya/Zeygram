package com.zeygram.data

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

data class ChatSummary(
    val id: String,
    val title: String,
    val memberIds: List<String>,
    val type: String
)

data class ChatMessage(
    val id: String,
    val senderId: String,
    val text: String,
    val createdAt: Timestamp?
)

/**
 * Firestore chat access for rooms that have already been provisioned by trusted backend code.
 * Rules enforce membership and sender identity; never trust client-provided sender IDs.
 */
class FirebaseChatRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private fun uid(): String = auth.currentUser?.uid
        ?: throw IllegalStateException("Silakan login terlebih dahulu.")

    fun observeMyChats(): Flow<List<ChatSummary>> = callbackFlow {
        val userId = uid()
        val registration = db.collection("chats")
            .whereArrayContains("memberIds", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val chats = snapshot?.documents.orEmpty().map { doc ->
                    ChatSummary(
                        id = doc.id,
                        title = doc.getString("title").orEmpty(),
                        memberIds = doc.get("memberIds") as? List<String> ?: emptyList(),
                        type = doc.getString("type").orEmpty()
                    )
                }
                trySend(chats)
            }
        awaitClose { registration.remove() }
    }

    fun observeMessages(chatId: String): Flow<List<ChatMessage>> = callbackFlow {
        require(chatId.isNotBlank()) { "ID chat tidak valid." }
        val registration = db.collection("chats").document(chatId)
            .collection("messages")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .limit(100)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val messages = snapshot?.documents.orEmpty().map { doc ->
                    ChatMessage(
                        id = doc.id,
                        senderId = doc.getString("senderId").orEmpty(),
                        text = doc.getString("text").orEmpty(),
                        createdAt = doc.getTimestamp("createdAt")
                    )
                }
                trySend(messages)
            }
        awaitClose { registration.remove() }
    }

    suspend fun sendText(chatId: String, text: String) {
        val safeText = text.trim()
        require(chatId.isNotBlank()) { "ID chat tidak valid." }
        require(safeText.isNotEmpty() && safeText.length <= 4000) { "Pesan harus 1–4000 karakter." }
        val senderId = uid()
        db.collection("chats").document(chatId)
            .collection("messages")
            .add(
                mapOf(
                    "senderId" to senderId,
                    "text" to safeText,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "kind" to "text"
                )
            ).await()
    }
}
