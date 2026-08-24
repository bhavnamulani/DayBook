package com.bhavna.dailytasks.data.repository

import com.bhavna.dailytasks.Category
import com.bhavna.dailytasks.data.local.CategoryDao
import com.bhavna.dailytasks.data.local.CategoryEntity
import com.bhavna.dailytasks.data.local.TaskDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CategoryRepository(
    private val categoryDao: CategoryDao,
    private val taskDao: TaskDao
) {

    fun getAllCategories(): Flow<List<Category>> {
        return categoryDao.getAllCategories().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    suspend fun getCategoryById(id: Long): Category? {
        return categoryDao.getCategoryById(id)?.toDomain()
    }

    suspend fun addCategory(name: String, icon: String, color: String): Long {
        val entity = CategoryEntity(
            name = name,
            icon = icon,
            color = color,
            isDefault = false
        )
        return categoryDao.insertCategory(entity)
    }

    suspend fun updateCategory(category: Category) {
        categoryDao.getCategoryById(category.id)?.let { entity ->
            categoryDao.updateCategory(
                entity.copy(
                    name = category.name,
                    icon = category.icon,
                    color = category.color
                )
            )
        }
    }

    suspend fun deleteCategory(categoryId: Long) {
        taskDao.clearCategoryForTasks(categoryId)
        categoryDao.deleteCategoryById(categoryId)
    }
}

private fun CategoryEntity.toDomain(): Category {
    return Category(
        id = id,
        name = name,
        icon = icon,
        color = color,
        isDefault = isDefault
    )
}
