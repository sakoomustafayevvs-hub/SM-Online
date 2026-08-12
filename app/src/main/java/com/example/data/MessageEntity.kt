package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val chatCode: String, // 6-digit friend code or chat ID
    val senderCode: String, // 6-digit sender code
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: Int = 3, // 1 = sending, 2 = sent, 3 = read
    val isImage: Boolean = false,
    val imageUrl: String? = null,
    val isVoiceNote: Boolean = false,
    val voiceDurationSec: Int = 0
)
