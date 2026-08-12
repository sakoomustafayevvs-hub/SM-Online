package com.example.ui

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ActiveCallState(
    val friendCode: String,
    val friendName: String,
    val avatarColorHex: String,
    val isVideo: Boolean
)

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    val repository = ChatRepository(db)

    val currentUser: StateFlow<UserEntity?> = repository.currentUserFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val friendsList: StateFlow<List<FriendEntity>> = repository.allFriendsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val statusesList: StateFlow<List<StatusEntity>> = repository.allStatusesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val callsList: StateFlow<List<CallEntity>> = repository.allCallsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected active chat
    val selectedFriendCode = MutableStateFlow<String?>(null)

    val selectedFriend: StateFlow<FriendEntity?> = combine(friendsList, selectedFriendCode) { friends, code ->
        if (code == null) null else friends.find { it.friendCode == code }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedChatMessages: StateFlow<List<MessageEntity>> = selectedFriendCode.flatMapLatest { code ->
        if (code == null) flowOf(emptyList())
        else repository.getMessagesForChat(code)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Dialog & Input states
    var showAddFriendDialog by mutableStateOf(false)
    var addFriendCodeInput by mutableStateOf("")
    var addFriendError by mutableStateOf<String?>(null)
    var addFriendSuccess by mutableStateOf<String?>(null)

    var showProfileScreen by mutableStateOf(false)
    var activeCallState by mutableStateOf<ActiveCallState?>(null)

    var searchQuery by mutableStateOf("")
    var isSearching by mutableStateOf(false)

    fun login(name: String, colorHex: String) {
        viewModelScope.launch {
            repository.loginOrCreateUser(name, colorHex)
        }
    }

    fun openChat(friendCode: String) {
        selectedFriendCode.value = friendCode
    }

    fun closeChat() {
        selectedFriendCode.value = null
    }

    fun addFriendByCode() {
        if (addFriendCodeInput.length != 6) {
            addFriendError = "Xahiş olunur 6 rəqəmli kodu tam daxil edin!"
            return
        }
        viewModelScope.launch {
            val result = repository.addFriendByCode(addFriendCodeInput)
            result.onSuccess { friend ->
                addFriendSuccess = "${friend.name} uğurla əlavə olundu! 🎉"
                addFriendError = null
                addFriendCodeInput = ""
                openChat(friend.friendCode)
                showAddFriendDialog = false
            }.onFailure { ex ->
                addFriendError = ex.message ?: "Əlavə edərkən xəta baş verdi"
                addFriendSuccess = null
            }
        }
    }

    fun sendMessage(chatCode: String, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.sendMessage(chatCode, text)
        }
    }

    fun sendVoiceNote(chatCode: String, durationSec: Int) {
        viewModelScope.launch {
            repository.sendMessage(
                chatCode = chatCode,
                text = "🎤 Səsli mesaj ($durationSec san)",
                isVoiceNote = true,
                voiceDurationSec = durationSec
            )
        }
    }

    fun sendImageMessage(chatCode: String) {
        viewModelScope.launch {
            val dummyImages = listOf(
                "https://picsum.photos/400/300",
                "https://picsum.photos/400/400",
                "https://picsum.photos/300/400"
            )
            repository.sendMessage(
                chatCode = chatCode,
                text = "📷 Şəkil göndərildi",
                isImage = true,
                imageUrl = dummyImages.random()
            )
        }
    }

    fun postStatus(text: String, colorHex: String) {
        viewModelScope.launch {
            repository.postStatus(text, colorHex)
        }
    }

    fun startCall(friendCode: String, friendName: String, avatarColorHex: String, isVideo: Boolean) {
        activeCallState = ActiveCallState(friendCode, friendName, avatarColorHex, isVideo)
        viewModelScope.launch {
            repository.logCall(friendCode, friendName, isVideo)
        }
    }

    fun endCall() {
        activeCallState = null
    }

    fun copyUserCodeToClipboard(context: Context, code: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("SM Online Kod", code)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "KOD KOPYALANDI: $code 📋", Toast.LENGTH_SHORT).show()
    }

    fun deleteFriend(friend: FriendEntity) {
        viewModelScope.launch {
            repository.deleteFriend(friend)
            if (selectedFriendCode.value == friend.friendCode) {
                closeChat()
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            selectedFriendCode.value = null
            showProfileScreen = false
        }
    }
}
