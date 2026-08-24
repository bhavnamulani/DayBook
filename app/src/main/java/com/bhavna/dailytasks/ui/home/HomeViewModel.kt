package com.bhavna.dailytasks.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.bhavna.dailytasks.Category
import com.bhavna.dailytasks.Task
import com.bhavna.dailytasks.data.UserPreferences
import com.bhavna.dailytasks.data.repository.CategoryRepository
import com.bhavna.dailytasks.data.repository.TaskRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

data class HomeUiState(
    val tasks: List<Task> = emptyList(),
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: Long? = null,
    val currentDate: LocalDate = LocalDate.now(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val showAddDialog: Boolean = false,
    val showDeleteDialog: Task? = null,
    val showManageCategories: Boolean = false,
    val userName: String = ""
) {
    val doneCount: Int get() = tasks.count { it.isDone }
    val totalCount: Int get() = tasks.size

    val formattedDate: String
        get() {
            val dayOfWeek = currentDate.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.ENGLISH).uppercase()
            val month = currentDate.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH).uppercase()
            val day = currentDate.dayOfMonth
            return "$dayOfWeek, $month $day"
        }

    val greeting: String
        get() {
            val hour = java.time.LocalTime.now().hour
            val timeGreeting = when {
                hour < 12 -> "Good morning"
                hour < 17 -> "Good afternoon"
                else -> "Good evening"
            }
            val emoji = when {
                hour < 6 -> "🌙"
                hour < 12 -> "☀️"
                hour < 17 -> "🌤️"
                else -> "🌙"
            }
            val nameDisplay = if (userName.isNotBlank()) ", $userName" else ""
            return "$timeGreeting$nameDisplay $emoji"
        }

    val dateKey: String
        get() = currentDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
}

class HomeViewModel(
    private val taskRepository: TaskRepository,
    private val categoryRepository: CategoryRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var taskCollectionJob: Job? = null

    init {
        loadUserName()
        loadCategories()
        loadTasks()
    }

    private fun loadUserName() {
        viewModelScope.launch {
            userPreferences.userName.collect { name ->
                _uiState.value = _uiState.value.copy(userName = name)
            }
        }
    }

    private fun loadCategories() {
        viewModelScope.launch {
            categoryRepository.getAllCategories()
                .catch { /* silently handle */ }
                .collect { categories ->
                    _uiState.value = _uiState.value.copy(categories = categories)
                }
        }
    }

    private fun loadTasks() {
        taskCollectionJob?.cancel()
        taskCollectionJob = viewModelScope.launch {
            val state = _uiState.value
            val flow = if (state.selectedCategoryId != null) {
                taskRepository.getTasksByDateAndCategory(state.dateKey, state.selectedCategoryId)
            } else {
                taskRepository.getTasksByDate(state.dateKey)
            }
            flow.catch { e ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load tasks"
                )
            }.collect { tasks ->
                _uiState.value = _uiState.value.copy(
                    tasks = tasks,
                    isLoading = false,
                    error = null
                )
            }
        }
    }

    fun onSelectCategory(categoryId: Long?) {
        _uiState.value = _uiState.value.copy(selectedCategoryId = categoryId, isLoading = true)
        loadTasks()
    }

    fun onToggleTask(task: Task) {
        viewModelScope.launch {
            try {
                taskRepository.toggleTask(task)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Failed to update task")
            }
        }
    }

    fun onShowAddDialog() {
        _uiState.value = _uiState.value.copy(showAddDialog = true)
    }

    fun onDismissAddDialog() {
        _uiState.value = _uiState.value.copy(showAddDialog = false)
    }

    fun onAddTask(text: String, categoryId: Long? = null) {
        if (text.isBlank()) return
        viewModelScope.launch {
            try {
                taskRepository.addTask(text.trim(), _uiState.value.dateKey, categoryId)
                _uiState.value = _uiState.value.copy(showAddDialog = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Failed to add task")
            }
        }
    }

    fun onRequestDelete(task: Task) {
        _uiState.value = _uiState.value.copy(showDeleteDialog = task)
    }

    fun onDismissDeleteDialog() {
        _uiState.value = _uiState.value.copy(showDeleteDialog = null)
    }

    fun onConfirmDelete(task: Task) {
        viewModelScope.launch {
            try {
                taskRepository.deleteTask(task.id)
                _uiState.value = _uiState.value.copy(showDeleteDialog = null)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Failed to delete task")
            }
        }
    }

    fun onNavigateDay(offset: Int) {
        val newDate = _uiState.value.currentDate.plusDays(offset.toLong())
        _uiState.value = _uiState.value.copy(currentDate = newDate, isLoading = true)
        loadTasks()
    }

    fun onShowManageCategories() {
        _uiState.value = _uiState.value.copy(showManageCategories = true)
    }

    fun onDismissManageCategories() {
        _uiState.value = _uiState.value.copy(showManageCategories = false)
    }

    fun onAddCategory(name: String, icon: String, color: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            try {
                categoryRepository.addCategory(name.trim(), icon, color)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Failed to add category")
            }
        }
    }

    fun onUpdateCategory(category: Category) {
        viewModelScope.launch {
            try {
                categoryRepository.updateCategory(category)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Failed to update category")
            }
        }
    }

    fun onDeleteCategory(categoryId: Long) {
        viewModelScope.launch {
            try {
                if (_uiState.value.selectedCategoryId == categoryId) {
                    _uiState.value = _uiState.value.copy(selectedCategoryId = null)
                    loadTasks()
                }
                categoryRepository.deleteCategory(categoryId)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Failed to delete category")
            }
        }
    }

    fun onClearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    class Factory(
        private val taskRepository: TaskRepository,
        private val categoryRepository: CategoryRepository,
        private val userPreferences: UserPreferences
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
                return HomeViewModel(taskRepository, categoryRepository, userPreferences) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
