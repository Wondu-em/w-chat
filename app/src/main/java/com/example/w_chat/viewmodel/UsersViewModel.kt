package com.example.w_chat.viewmodel

import android.util.Log
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.w_chat.model.AppUser
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class UsersViewModel : ViewModel() {
    private val me = Firebase.auth.currentUser?.uid

    private val _users = MutableStateFlow<List<AppUser>>(emptyList())
    val users = _users.asStateFlow()

    var loading by mutableStateOf(false); private set
    var searched by mutableStateOf(false); private set
    var error by mutableStateOf<String?>(null); private set

    fun search(q: String) {
        val query = q.trim().lowercase()
        if (query.isEmpty()) return
        loading = true; error = null

        Firebase.firestore.collection("users")
            .orderBy("email")
            .startAt(query)
            .endAt(query + "\uf8ff")
            .limit(20)
            .get()
            .addOnSuccessListener { snap ->
                loading = false; searched = true
                _users.value = snap.documents
                    .mapNotNull { it.toObject(AppUser::class.java)?.copy(uid = it.id) }
                    .filter { it.uid != me }
            }
            .addOnFailureListener {
                loading = false; searched = true
                Log.e("Users", "Search failed", it)
                error = it.localizedMessage
            }
    }
}