package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "friends")
data class FriendEntity(
    @PrimaryKey val friendCode: String, // 6-digit code e.g. "123456"
    val name: String,
    val statusMessage: String = "SM Online dostu 💬",
    val avatarColorHex: String = "#E91E63",
    val addedAt: Long = System.currentTimeMillis(),
    val isOnline: Boolean = true,
    val lastSeen: String = "Onlayn"
)
