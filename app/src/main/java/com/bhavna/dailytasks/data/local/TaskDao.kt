package com.bhavna.dailytasks.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    @Query("SELECT * FROM tasks WHERE date = :date ORDER BY position ASC, createdAt ASC")
    fun getTasksByDate(date: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getTaskById(id: Long): TaskEntity?

    @Query("SELECT * FROM tasks ORDER BY date DESC, position ASC")
    fun getAllTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE text LIKE '%' || :query || '%' ORDER BY date DESC")
    fun searchTasks(query: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC, position ASC")
    fun getTasksInRange(startDate: String, endDate: String): Flow<List<TaskEntity>>

    @Query("SELECT DISTINCT date FROM tasks ORDER BY date DESC")
    fun getDatesWithTasks(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTaskById(id: Long)

    @Query("SELECT COUNT(*) FROM tasks WHERE date = :date")
    suspend fun getTaskCountForDate(date: String): Int

    @Query("SELECT * FROM tasks WHERE date = :date AND categoryId = :categoryId ORDER BY position ASC, createdAt ASC")
    fun getTasksByDateAndCategory(date: String, categoryId: Long): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE text LIKE '%' || :query || '%' AND categoryId = :categoryId ORDER BY date DESC")
    fun searchTasksByCategory(query: String, categoryId: Long): Flow<List<TaskEntity>>

    @Query("UPDATE tasks SET categoryId = NULL WHERE categoryId = :categoryId")
    suspend fun clearCategoryForTasks(categoryId: Long)
}
