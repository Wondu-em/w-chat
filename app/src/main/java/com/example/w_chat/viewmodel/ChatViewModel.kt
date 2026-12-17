import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.w_chat.model.Message
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class ChatViewModel(
    private val chatId: String,
    private val otherUid: String,
    private val otherName: String
) : ViewModel() {
    private val db = Firebase.firestore
    private val me = Firebase.auth.currentUser!!
    val uid = me.uid
    private val myName = me.displayName?.takeIf { it.isNotBlank() } ?: me.email.orEmpty()
    private val chatRef = db.collection("chats").document(chatId)

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages = _messages.asStateFlow()

    private val registration = chatRef.collection("messages")
        .orderBy("timestamp")
        .addSnapshotListener { snap, error ->
            if (error != null) { Log.e("Chat", "Listen failed", error); return@addSnapshotListener }
            val list = snap?.documents?.mapNotNull {
                it.toObject(Message::class.java)?.copy(id = it.id)
            } ?: emptyList()
            _messages.value = list
            // Chat is open, so anything from the other person counts as read
            if (list.lastOrNull()?.senderId == otherUid) markRead()
        }

    fun markRead() {
        chatRef.update("unread.$uid", 0)   // fails harmlessly if the chat doesn't exist yet
    }

    fun send(text: String) {
        val t = text.trim()
        if (t.isEmpty()) return
        val batch = db.batch()

        batch.set(chatRef.collection("messages").document(), hashMapOf(
            "text" to t,
            "senderId" to uid,
            "senderName" to myName,
            "timestamp" to FieldValue.serverTimestamp()
        ))

        batch.set(chatRef, hashMapOf(
            "members" to listOf(uid, otherUid),
            "names" to mapOf(uid to myName, otherUid to otherName),
            "lastMessage" to t,
            "lastMessageAt" to FieldValue.serverTimestamp(),
            "lastSenderId" to uid,
            "unread" to mapOf(otherUid to FieldValue.increment(1))
        ), SetOptions.merge())

        batch.commit().addOnFailureListener { Log.e("Chat", "Send failed", it) }
    }

    override fun onCleared() { registration.remove() }
}