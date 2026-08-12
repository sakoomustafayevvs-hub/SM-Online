package com.example.data

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlin.random.Random

class ChatRepository(private val db: AppDatabase) {

    val currentUserFlow: Flow<UserEntity?> = db.userDao().getCurrentUserFlow()
    val allFriendsFlow: Flow<List<FriendEntity>> = db.friendDao().getAllFriendsFlow()
    val allStatusesFlow: Flow<List<StatusEntity>> = db.statusDao().getAllStatusesFlow()
    val allCallsFlow: Flow<List<CallEntity>> = db.callDao().getAllCallsFlow()

    // Preset contacts available in the SM Online network
    private val presetDirectory = mapOf(
        "100001" to PresetContact("SM Online Dəstək", "Avtomatik köməkçi bota xoş gəldiniz 🤖", "#128C7E"),
        "123456" to PresetContact("Aysel Əliyeva", "Məşğulam, yalnız təcili yazın 💬", "#E91E63"),
        "654321" to PresetContact("Elvin Məmmədov", "İşdəyəm 👨‍💻", "#3F51B5"),
        "999888" to PresetContact("Leyla Rəhimova", "Səyahətdə ✈️", "#9C27B0"),
        "777111" to PresetContact("Rəşad Qasımov", "Futbol matçındayam ⚽", "#4CAF50")
    )

    data class PresetContact(val name: String, val statusMessage: String, val colorHex: String)

    suspend fun loginOrCreateUser(name: String, avatarColorHex: String = "#128C7E"): UserEntity {
        val existing = db.userDao().getCurrentUser()
        if (existing != null) {
            val updated = existing.copy(name = name, avatarColorHex = avatarColorHex)
            db.userDao().insertUser(updated)
            return updated
        }

        // Generate unique 6-digit code
        var code: String
        do {
            code = Random.nextInt(100000, 999999).toString()
        } while (db.userDao().getUserByCode(code) != null)

        val newUser = UserEntity(
            userCode = code,
            name = name.ifBlank { "Istifadəçi" },
            statusMessage = "Salam! Mən SM Online istifadə edirəm 👋",
            avatarColorHex = avatarColorHex,
            isCurrentUser = true
        )
        db.userDao().insertUser(newUser)

        // Seed Support Bot as default contact
        seedDefaultContactsAndMessages(newUser.userCode)

        return newUser
    }

    private suspend fun seedDefaultContactsAndMessages(userCode: String) {
        val botCode = "100001"
        if (db.friendDao().getFriendByCode(botCode) == null) {
            val bot = FriendEntity(
                friendCode = botCode,
                name = "SM Online Dəstək",
                statusMessage = "SM Online Rəsmi Dəstək Xidməti 🤖",
                avatarColorHex = "#128C7E",
                isOnline = true,
                lastSeen = "Onlayn"
            )
            db.friendDao().insertFriend(bot)

            val welcomeMsg = MessageEntity(
                chatCode = botCode,
                senderCode = botCode,
                text = "Salam! SM Online tətbiqinə xoş gəlmisiniz 🎉\nSizin 6 rəqəmli xüsusi kodunuz hazır oldu. Dostlarınızı 6 rəqəmli kodları ilə əlavə edə bilərsiniz!",
                timestamp = System.currentTimeMillis() - 60000,
                status = 3
            )
            db.messageDao().insertMessage(welcomeMsg)
        }

        // Seed initial statuses
        if (db.statusDao().getAllStatusesFlow() == null) {
            db.statusDao().insertStatus(
                StatusEntity(
                    userCode = "100001",
                    userName = "SM Online",
                    text = "Xoş gəldiniz! SM Online yeni versiya istifadəyə verildi ✨",
                    bgColorHex = "#075E54"
                )
            )
        }
    }

    suspend fun addFriendByCode(code: String): Result<FriendEntity> {
        val trimmedCode = code.trim()
        if (trimmedCode.length != 6 || !trimmedCode.all { it.isDigit() }) {
            return Result.failure(Exception("Kod 6 rəqəmdən ibarət olmalıdır!"))
        }

        val currentUser = db.userDao().getCurrentUser()
        if (currentUser?.userCode == trimmedCode) {
            return Result.failure(Exception("Öz kodunuzu əlavə edə bilməzsiniz!"))
        }

        val existingFriend = db.friendDao().getFriendByCode(trimmedCode)
        if (existingFriend != null) {
            return Result.success(existingFriend)
        }

        // Check if code belongs to preset directory
        val preset = presetDirectory[trimmedCode]
        val friendName = preset?.name ?: "Dost #$trimmedCode"
        val friendStatus = preset?.statusMessage ?: "SM Online istifadəçisi 📱"
        val friendColor = preset?.colorHex ?: listOf("#FF5722", "#9C27B0", "#2196F3", "#4CAF50").random()

        val newFriend = FriendEntity(
            friendCode = trimmedCode,
            name = friendName,
            statusMessage = friendStatus,
            avatarColorHex = friendColor,
            isOnline = true,
            lastSeen = "Onlayn"
        )

        db.friendDao().insertFriend(newFriend)

        // Insert welcoming introductory message for new friend
        val sysMsg = MessageEntity(
            chatCode = trimmedCode,
            senderCode = trimmedCode,
            text = "Salam! $friendName sizə SM Online-da qoşuldu 👋 Kodu: $trimmedCode",
            timestamp = System.currentTimeMillis(),
            status = 3
        )
        db.messageDao().insertMessage(sysMsg)

        return Result.success(newFriend)
    }

    fun getMessagesForChat(chatCode: String): Flow<List<MessageEntity>> {
        return db.messageDao().getMessagesForChatFlow(chatCode)
    }

    suspend fun sendMessage(
        chatCode: String,
        text: String,
        isImage: Boolean = false,
        imageUrl: String? = null,
        isVoiceNote: Boolean = false,
        voiceDurationSec: Int = 0
    ) {
        val currentUser = db.userDao().getCurrentUser() ?: return
        val msg = MessageEntity(
            chatCode = chatCode,
            senderCode = currentUser.userCode,
            text = text,
            timestamp = System.currentTimeMillis(),
            status = 2,
            isImage = isImage,
            imageUrl = imageUrl,
            isVoiceNote = isVoiceNote,
            voiceDurationSec = voiceDurationSec
        )
        db.messageDao().insertMessage(msg)

        // Trigger bot / auto response simulation
        CoroutineScope(Dispatchers.IO).launch {
            delay(1200)
            generateAutoReply(chatCode, text, currentUser.name)
        }
    }

    private suspend fun generateAutoReply(chatCode: String, userText: String, userName: String) {
        val replyText = when {
            chatCode == "100001" -> {
                when {
                    userText.contains("salam", ignoreCase = true) || userText.contains("mənə", ignoreCase = true) ->
                        "Salam $userName! Sizə necə kömək edə bilərəm? Dost əlavə etmək üçün yuxarıdakı '+' düyməsini sıxın və onların 6 rəqəmli kodunu daxil edin."
                    userText.contains("kod", ignoreCase = true) ->
                        "Sizin xüsusi 6 rəqəmli kodunuz profilinizdə görünür. Bu kodu dostlarınıza göndərərək sizinlə mesajlaşmalarını təmin edə bilərsiniz."
                    else ->
                        "Aydın oldu! SM Online Dəstək xidməti olaraq hər zaman buradayıq 👍 Qeyd: 123456, 654321, 999888 kodlu sınaq dostlarımızı da əlavə edə bilərsiniz!"
                }
            }
            else -> {
                val replies = listOf(
                    "Salam! Nə var nə yox? 😊",
                    "Mesajını oxudum, çox sağ ol! 👍",
                    "Aha tamamilə razıyam 💬",
                    "Əla, tezliklə zəng edəcəm!",
                    "Aha bildim, uşaqlarla danışarıq 🚀",
                    "SM Online çox rahat tətbiqdir, elə deyil? 🔥"
                )
                replies.random()
            }
        }

        val replyMsg = MessageEntity(
            chatCode = chatCode,
            senderCode = chatCode,
            text = replyText,
            timestamp = System.currentTimeMillis(),
            status = 3
        )
        db.messageDao().insertMessage(replyMsg)
    }

    suspend fun postStatus(text: String, bgColorHex: String) {
        val user = db.userDao().getCurrentUser() ?: return
        val status = StatusEntity(
            userCode = user.userCode,
            userName = user.name,
            text = text,
            bgColorHex = bgColorHex,
            timestamp = System.currentTimeMillis()
        )
        db.statusDao().insertStatus(status)
    }

    suspend fun logCall(friendCode: String, friendName: String, isVideo: Boolean) {
        val call = CallEntity(
            friendCode = friendCode,
            friendName = friendName,
            isVideo = isVideo,
            isIncoming = false,
            isMissed = false,
            timestamp = System.currentTimeMillis()
        )
        db.callDao().insertCall(call)
    }

    suspend fun updateProfile(name: String, statusMessage: String, avatarColorHex: String) {
        val current = db.userDao().getCurrentUser() ?: return
        val updated = current.copy(
            name = name,
            statusMessage = statusMessage,
            avatarColorHex = avatarColorHex
        )
        db.userDao().insertUser(updated)
    }

    suspend fun deleteFriend(friend: FriendEntity) {
        db.friendDao().deleteFriend(friend)
        db.messageDao().deleteChatHistory(friend.friendCode)
    }

    suspend fun logout() {
        db.userDao().clearCurrentUser()
    }
}
