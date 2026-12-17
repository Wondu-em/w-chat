package com.example.w_chat.view

import ChatScreen
import ChatViewModel
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.w_chat.model.chatIdFor
import com.example.w_chat.viewmodel.InboxViewModel
import com.example.w_chat.viewmodel.UsersViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore

@Composable
fun AppNav(onSignOut: () -> Unit) {
    val nav = rememberNavController()
    val me = Firebase.auth.currentUser?.uid.orEmpty()

    LaunchedEffect(me) { saveProfile() }

    NavHost(nav, startDestination = "inbox") {

        composable("inbox") {
            val vm: InboxViewModel = viewModel(key = "inbox-$me")
            InboxScreen(
                vm = vm,
                onOpenChat = { chat ->
                    nav.navigate("chat/${chat.id}/${chat.otherUid(me)}/${Uri.encode(chat.otherName(me))}")
                },
                onNewChat = { nav.navigate("new") },
                onSignOut = onSignOut
            )
        }

        composable("new") {
            val vm: UsersViewModel = viewModel()
            NewChatScreen(
                vm = vm,
                onPick = { u ->
                    nav.navigate("chat/${chatIdFor(me, u.uid)}/${u.uid}/${Uri.encode(u.name)}") {
                        popUpTo("inbox")
                    }
                },
                onBack = { nav.popBackStack() }
            )
        }

        composable(
            "chat/{chatId}/{otherUid}/{otherName}",
            arguments = listOf(
                navArgument("chatId") { type = NavType.StringType },
                navArgument("otherUid") { type = NavType.StringType },
                navArgument("otherName") { type = NavType.StringType }
            )
        ) { entry ->
            val chatId = entry.arguments?.getString("chatId").orEmpty()
            val otherUid = entry.arguments?.getString("otherUid").orEmpty()
            val otherName = entry.arguments?.getString("otherName").orEmpty()

            val vm: ChatViewModel = viewModel(
                key = "$me-$chatId",
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T =
                        ChatViewModel(chatId, otherUid, otherName) as T
                }
            )
            ChatScreen(vm, title = otherName, onBack = { nav.popBackStack() })
        }
    }
}

fun saveProfile() {
    val u = Firebase.auth.currentUser ?: return
    Firebase.firestore.collection("users").document(u.uid).set(
        mapOf(
            "name" to (u.displayName?.takeIf { it.isNotBlank() } ?: u.email.orEmpty()),
            "email" to u.email.orEmpty().lowercase()
        ),
        SetOptions.merge()
    )
}
