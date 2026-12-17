package com.example.w_chat.model

import com.google.firebase.Timestamp

data class Chat(
    val id: String = "",
    val members: List<String> = emptyList(),
    val names: Map<String, String> = emptyMap(),
    val lastMessage: String = "",
    val lastMessageAt: Timestamp? = null,
    val lastSenderId: String = "",
    val unread: Map<String, Long> = emptyMap()
) {
    fun otherUid(me: String) = members.firstOrNull { it != me } ?: ""
    fun otherName(me: String) = names[otherUid(me)] ?: "Unknown"
}

data class AppUser(
    val uid: String = "",
    val name: String = "",
    val email: String = ""
)

// Message stays the same as before
fun chatIdFor(a: String, b: String) = listOf(a, b).sorted().joinToString("_")