package com.bhavna.dailytasks.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val icon: String,
    val color: String,
    val createdAt: Long = System.currentTimeMillis(),
    val isDefault: Boolean = false
)
