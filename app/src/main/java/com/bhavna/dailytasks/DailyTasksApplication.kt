package com.bhavna.dailytasks

import android.app.Application
import com.bhavna.dailytasks.data.UserPreferences
import com.bhavna.dailytasks.data.local.AppDatabase
import com.bhavna.dailytasks.data.repository.CategoryRepository
import com.bhavna.dailytasks.data.repository.TaskRepository

class DailyTasksApplication : Application() {

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val taskRepository: TaskRepository by lazy { TaskRepository(database.taskDao()) }
    val categoryRepository: CategoryRepository by lazy {
        CategoryRepository(database.categoryDao(), database.taskDao())
    }
    val userPreferences: UserPreferences by lazy { UserPreferences(this) }
}
