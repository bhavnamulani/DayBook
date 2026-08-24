package com.bhavna.dailytasks.data.repository

import com.bhavna.dailytasks.Task
import com.bhavna.dailytasks.data.local.TaskDao
import com.bhavna.dailytasks.data.local.TaskEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TaskRepository(private val taskDao: TaskDao) {

    fun getTasksByDate(date: String): Flow<List<Task>> {
        return taskDao.getTasksByDate(date).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    fun getTasksByDateAndCategory(date: String, categoryId: Long): Flow<List<Task>> {
        return taskDao.getTasksByDateAndCategory(date, categoryId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    fun searchTasks(query: String): Flow<List<Task>> {
        return taskDao.searchTasks(query).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    fun getDatesWithTasks(): Flow<List<String>> {
        return taskDao.getDatesWithTasks()
    }

    suspend fun addTask(text: String, date: String, categoryId: Long? = null): Long {
        val count = taskDao.getTaskCountForDate(date)
        val entity = TaskEntity(
            text = text,
            date = date,
            position = count,
            categoryId = categoryId
        )
        return taskDao.insertTask(entity)
    }

    suspend fun toggleTask(task: Task) {
        taskDao.getTaskById(task.id.toLong())?.let { entity ->
            taskDao.updateTask(entity.copy(isDone = !entity.isDone))
        }
    }

    suspend fun deleteTask(taskId: Int) {
        taskDao.deleteTaskById(taskId.toLong())
    }

    suspend fun updateTaskText(taskId: Int, newText: String) {
        taskDao.getTaskById(taskId.toLong())?.let { entity ->
            taskDao.updateTask(entity.copy(text = newText))
        }
    }

    suspend fun updateTaskCategory(taskId: Int, categoryId: Long?) {
        taskDao.getTaskById(taskId.toLong())?.let { entity ->
            taskDao.updateTask(entity.copy(categoryId = categoryId))
        }
    }
}

private fun TaskEntity.toDomain(): Task {
    return Task(
        id = id.toInt(),
        text = text,
        isDone = isDone,
        categoryId = categoryId
    )
}
