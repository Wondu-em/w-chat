package com.example.w_chat.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.w_chat.model.Chat
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class InboxViewModel : ViewModel() {
    val uid = Firebase.auth.currentUser?.uid.orEmpty()
    private val _chats = MutableStateFlow<List<Chat>>(emptyList())
    val chats = _chats.asStateFlow()

    private val registration = Firebase.firestore.collection("chats")
        .whereArrayContains("members", uid)
        .orderBy("lastMessageAt", Query.Direction.DESCENDING)
        .addSnapshotListener { snap, error ->
            if (error != null) { Log.e("Inbox", "Listen failed", error); return@addSnapshotListener }
            _chats.value = snap?.documents?.mapNotNull {
                it.toObject(Chat::class.java)?.copy(id = it.id)
            } ?: emptyList()
        }

    override fun onCleared() { registration.remove() }
}