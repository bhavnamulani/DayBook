package com.bhavna.dailytasks

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bhavna.dailytasks.ui.components.CategoryChip
import com.bhavna.dailytasks.ui.components.CategorySelector
import com.bhavna.dailytasks.ui.components.parseColor
import com.bhavna.dailytasks.ui.home.HomeUiState
import com.bhavna.dailytasks.ui.theme.Ink
import com.bhavna.dailytasks.ui.theme.InkSoft
import com.bhavna.dailytasks.ui.theme.MarginRed
import com.bhavna.dailytasks.ui.theme.Paper
import com.bhavna.dailytasks.ui.theme.RuleLine
import com.bhavna.dailytasks.ui.theme.Sage

@Composable
fun TodaysPage(
    uiState: HomeUiState,
    onToggleTask: (Task) -> Unit,
    onAddClick: () -> Unit,
    onDeleteRequest: (Task) -> Unit,
    onNavigateDay: (Int) -> Unit,
    onSelectCategory: (Long?) -> Unit = {},
    onManageCategories: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper)
    ) {
        // Layer 1: Ruled lines background
        RuledLinesBackground()

        // Layer 2: Red margin line
        MarginLine()

        // Layer 3: Stitches binding
        StitchesBinding()

        // Layer 4: Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 54.dp, end = 26.dp, top = 64.dp, bottom = 110.dp)
                .verticalScroll(rememberScrollState())
        ) {
            HeaderSection(
                formattedDate = uiState.formattedDate,
                greeting = uiState.greeting,
                streakText = "Day 42"
            )

            Spacer(Modifier.height(10.dp))

            // Category filter chips
            if (uiState.categories.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "CATEGORIES",
                        style = TextStyle(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.5.sp,
                            color = InkSoft.copy(alpha = 0.4f)
                        )
                    )
                    Text(
                        "Manage",
                        style = TextStyle(
                            fontSize = 11.sp,
                            color = Sage.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onManageCategories
                        )
                    )
                }
                Spacer(Modifier.height(6.dp))
                CategorySelector(
                    categories = uiState.categories,
                    selectedCategoryId = uiState.selectedCategoryId,
                    onSelect = onSelectCategory
                )
                Spacer(Modifier.height(10.dp))
            }

            if (uiState.tasks.isEmpty() && !uiState.isLoading) {
                // Empty state
                val selectedCat = uiState.categories.find { it.id == uiState.selectedCategoryId }
                val emptyText = if (selectedCat != null) {
                    "No ${selectedCat.name} entries yet."
                } else {
                    "Nothing on this page yet.\nTap below to add your first task."
                }
                Spacer(Modifier.height(40.dp))
                Text(
                    emptyText,
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontStyle = FontStyle.Italic,
                        color = InkSoft.copy(alpha = 0.5f),
                        lineHeight = 24.sp
                    )
                )
                Spacer(Modifier.height(20.dp))
            }

            // Task list
            uiState.tasks.forEach { task ->
                val taskCat = uiState.categories.find { it.id == task.categoryId }
                TaskItem(
                    task = task,
                    onToggle = { onToggleTask(task) },
                    onLongPress = { onDeleteRequest(task) },
                    categoryIcon = taskCat?.icon
                )
            }

            // Add row
            AddTaskRow(onClick = onAddClick)
        }

        // Day navigation arrows
        Text(
            "← Yesterday",
            style = TextStyle(fontSize = 13.sp, color = InkSoft.copy(alpha = 0.35f)),
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = 8.dp)
                .clickable { onNavigateDay(-1) }
        )
        Text(
            "Tomorrow →",
            style = TextStyle(fontSize = 13.sp, color = InkSoft.copy(alpha = 0.35f)),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = (-8).dp)
                .clickable { onNavigateDay(1) }
        )

        // Layer 5: Footer pinned to bottom
        FooterSection(
            modifier = Modifier.align(Alignment.BottomCenter),
            doneCount = uiState.doneCount,
            totalCount = uiState.totalCount
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun TodaysPagePreview() {
    val previewState = HomeUiState(
        tasks = listOf(
            Task(1, "Finish login API", true),
            Task(2, "Go for a walk", true),
            Task(3, "Call Mom", false),
            Task(4, "Buy groceries", false),
            Task(5, "Learn AI for 1 hour", false)
        ),
        isLoading = false
    )
    TodaysPage(
        uiState = previewState,
        onToggleTask = {},
        onAddClick = {},
        onDeleteRequest = {},
        onNavigateDay = {},
        onSelectCategory = {},
        onManageCategories = {}
    )
}

@Composable
fun RuledLinesBackground() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val lineSpacing = 44.dp.toPx()
        val startY = 128.dp.toPx()
        var y = startY
        while (y < size.height) {
            drawLine(
                color = RuleLine,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1f
            )
            y += lineSpacing
        }
    }
}

@Composable
fun MarginLine() {
    Box(
        Modifier
            .offset(x = 38.dp)
            .width(1.5.dp)
            .fillMaxHeight()
            .background(MarginRed.copy(alpha = 0.55f))
    )
}

@Composable
fun StitchesBinding() {
    Canvas(
        modifier = Modifier
            .offset(x = 14.dp)
            .width(8.dp)
            .fillMaxHeight()
    ) {
        val dashHeight = 2.dp.toPx()
        val gapHeight = 14.dp.toPx()
        var y = 0f
        while (y < size.height) {
            drawLine(
                color = InkSoft.copy(alpha = 0.6f),
                start = Offset(size.width / 2, y),
                end = Offset(size.width / 2, y + dashHeight),
                strokeWidth = 2f
            )
            y += dashHeight + gapHeight
        }
    }
}

@Composable
fun HeaderSection(
    formattedDate: String = "MONDAY, AUGUST 24",
    greeting: String = "Good morning, Bhavna ☀️",
    streakText: String = "Day 42"
) {
    // Row 1: Date + Streak
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            formattedDate,
            style = TextStyle(
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                letterSpacing = 1.5.sp,
                color = InkSoft
            )
        )
        Text(
            streakText,
            style = TextStyle(
                fontSize = 11.sp,
                color = InkSoft
            )
        )
    }

    // Greeting
    Text(
        greeting,
        style = TextStyle(
            fontWeight = FontWeight.Medium,
            fontStyle = FontStyle.Italic,
            fontSize = 34.sp,
            lineHeight = 39.sp,
            color = Ink
        ),
        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
    )

    // Subline
    Text(
        "Here's your fresh page.",
        style = TextStyle(
            fontSize = 15.sp,
            color = InkSoft
        )
    )

    Spacer(Modifier.height(26.dp))

    // Section label
    Text(
        "TODAY'S PAGE",
        style = TextStyle(
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            letterSpacing = 2.sp,
            color = MarginRed.copy(alpha = 0.75f)
        )
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TaskItem(task: Task, onToggle: () -> Unit, onLongPress: () -> Unit = {}, categoryIcon: String? = null) {
    // Animated values
    val checkProgress by animateFloatAsState(
        targetValue = if (task.isDone) 1f else 0f,
        animationSpec = tween(durationMillis = 350),
        label = "check"
    )
    val circleColor by animateColorAsState(
        targetValue = if (task.isDone) Sage else InkSoft.copy(alpha = 0.55f),
        animationSpec = tween(durationMillis = 250),
        label = "circleColor"
    )
    val textColor by animateColorAsState(
        targetValue = if (task.isDone) InkSoft.copy(alpha = 0.55f) else Ink,
        animationSpec = tween(durationMillis = 300),
        label = "textColor"
    )
    val strikeWidth by animateFloatAsState(
        targetValue = if (task.isDone) 1f else 0f,
        animationSpec = tween(durationMillis = 280, delayMillis = 100),
        label = "strike"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onToggle,
                onLongClick = onLongPress
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Animated circle checkbox
        Canvas(modifier = Modifier.size(22.dp)) {
            drawCircle(
                color = circleColor,
                radius = 10.dp.toPx(),
                style = Stroke(width = 1.6.dp.toPx())
            )

            // Animated checkmark — draws in progressively
            if (checkProgress > 0f) {
                val checkPath = Path().apply {
                    moveTo(6.dp.toPx(), 11.dp.toPx())
                    lineTo(9.dp.toPx(), 14.dp.toPx())
                    lineTo(15.dp.toPx(), 7.dp.toPx())
                }
                drawPath(
                    path = checkPath,
                    color = Sage.copy(alpha = checkProgress),
                    style = Stroke(
                        width = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(26.dp.toPx() * checkProgress, 26.dp.toPx()),
                            0f
                        )
                    )
                )
            }
        }

        Spacer(Modifier.width(14.dp))

        // Category icon
        if (categoryIcon != null) {
            Text(categoryIcon, fontSize = 13.sp)
            Spacer(Modifier.width(6.dp))
        }

        // Task text with animated strikethrough line drawn over it
        Box {
            Text(
                task.text,
                style = TextStyle(
                    fontSize = 19.sp,
                    color = textColor
                )
            )

            // Sage-colored strikethrough that grows from left
            if (strikeWidth > 0f) {
                Canvas(
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer { clip = true }
                ) {
                    drawLine(
                        color = Sage.copy(alpha = 0.55f),
                        start = Offset(0f, size.height * 0.52f),
                        end = Offset(size.width * strikeWidth, size.height * 0.52f),
                        strokeWidth = 1.8.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

@Composable
fun AddTaskRow(onClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .padding(top = 2.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Dashed circle
        Canvas(modifier = Modifier.size(22.dp)) {
            drawCircle(
                color = InkSoft.copy(alpha = 0.5f),
                radius = 10.dp.toPx(),
                style = Stroke(
                    width = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(
                        floatArrayOf(4.dp.toPx(), 4.dp.toPx()),
                        0f
                    )
                )
            )
        }

        Spacer(Modifier.width(14.dp))

        Text(
            "Add to today's page…",
            style = TextStyle(
                fontSize = 18.sp,
                color = InkSoft.copy(alpha = 0.55f)
            )
        )
    }
}

@Composable
fun FooterSection(modifier: Modifier = Modifier, doneCount: Int, totalCount: Int) {
    val progress by animateFloatAsState(
        targetValue = if (totalCount > 0) doneCount.toFloat() / totalCount else 0f,
        animationSpec = tween(durationMillis = 500),
        label = "progress"
    )

    val encouragement = when {
        doneCount == 0 -> "A fresh start awaits"
        doneCount < totalCount / 2 -> "You're on your way"
        doneCount < totalCount -> "You're doing great today ✨"
        else -> "All done — enjoy the rest of your day ☀️"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 54.dp, end = 26.dp, bottom = 34.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = Ink)) {
                        append("$doneCount")
                    }
                    withStyle(SpanStyle(color = InkSoft.copy(alpha = 0.5f))) {
                        append(" / $totalCount")
                    }
                    append(" completed")
                },
                style = TextStyle(
                    fontSize = 11.sp,
                    color = InkSoft,
                    letterSpacing = 0.3.sp
                )
            )
        }

        Spacer(Modifier.height(8.dp))

        // Custom rounded progress bar
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
        ) {
            // Track
            drawRoundRect(
                color = RuleLine,
                cornerRadius = CornerRadius(2.dp.toPx()),
                size = Size(size.width, size.height)
            )
            // Fill
            if (progress > 0f) {
                drawRoundRect(
                    color = Sage,
                    cornerRadius = CornerRadius(2.dp.toPx()),
                    size = Size(size.width * progress, size.height)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Motivational line
        Text(
            encouragement,
            style = TextStyle(
                fontSize = 12.sp,
                fontStyle = FontStyle.Italic,
                color = InkSoft.copy(alpha = 0.6f),
                letterSpacing = 0.2.sp
            )
        )
    }
}

@Composable
fun AddTaskDialog(
    categories: List<Category> = emptyList(),
    onDismiss: () -> Unit,
    onConfirm: (text: String, categoryId: Long?) -> Unit
) {
    var text by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Paper,
        title = {
            Text(
                "Add to today's page",
                style = TextStyle(
                    fontWeight = FontWeight.Medium,
                    fontStyle = FontStyle.Italic,
                    fontSize = 20.sp,
                    color = Ink
                )
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = {
                        Text(
                            "What's on your mind?",
                            style = TextStyle(color = InkSoft.copy(alpha = 0.5f))
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Sage,
                        unfocusedBorderColor = RuleLine,
                        cursorColor = Ink,
                        focusedTextColor = Ink,
                        unfocusedTextColor = Ink
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                if (categories.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    Text(
                        "CATEGORY",
                        style = TextStyle(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.5.sp,
                            color = InkSoft.copy(alpha = 0.4f)
                        )
                    )
                    Spacer(Modifier.height(6.dp))
                    CategorySelector(
                        categories = categories,
                        selectedCategoryId = selectedCategoryId,
                        onSelect = { selectedCategoryId = it },
                        showAllOption = false
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(text, selectedCategoryId) },
                enabled = text.isNotBlank()
            ) {
                Text(
                    "Add",
                    color = if (text.isNotBlank()) Sage else InkSoft.copy(alpha = 0.3f)
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = InkSoft)
            }
        }
    )
}

@Composable
fun DeleteTaskDialog(
    task: Task,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Paper,
        title = {
            Text(
                "Remove task?",
                style = TextStyle(
                    fontWeight = FontWeight.Medium,
                    fontSize = 18.sp,
                    color = Ink
                )
            )
        },
        text = {
            Text(
                "\"${task.text}\" will be removed from this page.",
                style = TextStyle(
                    fontSize = 14.sp,
                    color = InkSoft
                )
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Remove", color = MarginRed)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Keep", color = InkSoft)
            }
        }
    )
}