package com.bhavna.dailytasks

data class Task(
    val id: Int,
    val text: String,
    val isDone: Boolean,
    val categoryId: Long? = null
)