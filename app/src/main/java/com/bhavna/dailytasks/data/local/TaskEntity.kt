package com.bhavna.dailytasks.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val text: String,
    val isDone: Boolean = false,
    val date: String, // "yyyy-MM-dd"
    val createdAt: Long = System.currentTimeMillis(),
    val position: Int = 0,
    val categoryId: Long? = null
)
