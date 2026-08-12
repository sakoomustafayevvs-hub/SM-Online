package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.ChatViewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SMOnlineApp()
                }
            }
        }
    }
}

@Composable
fun SMOnlineApp(viewModel: ChatViewModel = viewModel()) {
    val currentUser by viewModel.currentUser.collectAsState()
    val selectedFriend by viewModel.selectedFriend.collectAsState()
    val selectedChatMessages by viewModel.selectedChatMessages.collectAsState()

    if (currentUser == null) {
        LoginScreen(
            onLogin = { name, colorHex ->
                viewModel.login(name, colorHex)
            }
        )
    } else {
        when {
            viewModel.showProfileScreen -> {
                ProfileScreen(
                    viewModel = viewModel,
                    onBack = { viewModel.showProfileScreen = false }
                )
            }
            selectedFriend != null -> {
                ChatDetailScreen(
                    viewModel = viewModel,
                    friend = selectedFriend!!,
                    messages = selectedChatMessages,
                    onBack = { viewModel.closeChat() }
                )
            }
            else -> {
                MainScreen(viewModel = viewModel)
            }
        }

        if (viewModel.showAddFriendDialog) {
            AddFriendDialog(
                viewModel = viewModel,
                onDismiss = { viewModel.showAddFriendDialog = false }
            )
        }

        viewModel.activeCallState?.let { callState ->
            CallDialog(
                callState = callState,
                onEndCall = { viewModel.endCall() }
            )
        }
    }
}
