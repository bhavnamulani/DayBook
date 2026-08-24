package com.bhavna.dailytasks

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bhavna.dailytasks.ui.categories.ManageCategoriesSheet
import com.bhavna.dailytasks.ui.home.HomeViewModel
import com.bhavna.dailytasks.ui.onboarding.OnboardingScreen
import com.bhavna.dailytasks.ui.splash.DayBookSplashScreen
import com.bhavna.dailytasks.ui.theme.DailyTasksTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val app = application as DailyTasksApplication
            val viewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.Factory(
                    app.taskRepository, app.categoryRepository, app.userPreferences
                )
            )
            val uiState by viewModel.uiState.collectAsState()
            val isOnboardingComplete by app.userPreferences.isOnboardingComplete
                .collectAsState(initial = true) // default true to avoid flash
            var showSplash by rememberSaveable { mutableStateOf(true) }
            val scope = rememberCoroutineScope()

            DailyTasksTheme {
                AnimatedContent(
                    targetState = when {
                        !isOnboardingComplete -> "onboarding"
                        showSplash -> "splash"
                        else -> "main"
                    },
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "appState"
                ) { screen ->
                    when (screen) {
                        "onboarding" -> {
                            OnboardingScreen(onComplete = { name ->
                                scope.launch {
                                    app.userPreferences.saveUserName(name)
                                }
                            })
                        }
                        "splash" -> {
                            DayBookSplashScreen(onSplashFinished = { showSplash = false })
                        }
                        else -> {
                            TodaysPage(
                                uiState = uiState,
                                onToggleTask = viewModel::onToggleTask,
                                onAddClick = viewModel::onShowAddDialog,
                                onDeleteRequest = viewModel::onRequestDelete,
                                onNavigateDay = viewModel::onNavigateDay,
                                onSelectCategory = viewModel::onSelectCategory,
                                onManageCategories = viewModel::onShowManageCategories
                            )
                        }
                    }
                }

                // Add task dialog
                if (isOnboardingComplete && !showSplash && uiState.showAddDialog) {
                    AddTaskDialog(
                        categories = uiState.categories,
                        onDismiss = viewModel::onDismissAddDialog,
                        onConfirm = { text, catId -> viewModel.onAddTask(text, catId) }
                    )
                }

                // Delete confirmation dialog
                if (isOnboardingComplete && !showSplash) {
                    uiState.showDeleteDialog?.let { task ->
                        DeleteTaskDialog(
                            task = task,
                            onDismiss = viewModel::onDismissDeleteDialog,
                            onConfirm = { viewModel.onConfirmDelete(task) }
                        )
                    }
                }

                // Manage categories overlay
                AnimatedVisibility(
                    visible = isOnboardingComplete && !showSplash && uiState.showManageCategories,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                ) {
                    ManageCategoriesSheet(
                        categories = uiState.categories,
                        onAdd = viewModel::onAddCategory,
                        onUpdate = viewModel::onUpdateCategory,
                        onDelete = viewModel::onDeleteCategory,
                        onDismiss = viewModel::onDismissManageCategories
                    )
                }
            }
        }
    }
}