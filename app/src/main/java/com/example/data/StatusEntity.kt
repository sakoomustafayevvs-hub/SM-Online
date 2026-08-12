package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "statuses")
data class StatusEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userCode: String,
    val userName: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val bgColorHex: String = "#075E54"
)
