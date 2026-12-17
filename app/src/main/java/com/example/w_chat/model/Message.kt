package com.example.w_chat.model

import com.google.firebase.Timestamp


data class Message(
    val id:String="",
    val senderName: String = "",
    val text:String="",
    val senderId:String="",
    val timestamp: Timestamp?=null
)
