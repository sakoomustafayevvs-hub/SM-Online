package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val userCode: String, // Unique 6-digit code e.g. "849201"
    val name: String,
    val statusMessage: String = "Salam! Mən SM Online istifadə edirəm 👋",
    val avatarColorHex: String = "#128C7E",
    val isCurrentUser: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
