package com.bhavna.dailytasks.ui.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bhavna.dailytasks.Category
import com.bhavna.dailytasks.ui.components.parseColor
import com.bhavna.dailytasks.ui.theme.Ink
import com.bhavna.dailytasks.ui.theme.InkSoft
import com.bhavna.dailytasks.ui.theme.MarginRed
import com.bhavna.dailytasks.ui.theme.Paper
import com.bhavna.dailytasks.ui.theme.RuleLine
import com.bhavna.dailytasks.ui.theme.Sage

@Composable
fun ManageCategoriesSheet(
    categories: List<Category>,
    onAdd: (name: String, icon: String, color: String) -> Unit,
    onUpdate: (Category) -> Unit,
    onDelete: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<Category?>(null) }
    var deletingCategory by remember { mutableStateOf<Category?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper)
            .padding(top = 48.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Manage Categories",
                    style = TextStyle(
                        fontWeight = FontWeight.Medium,
                        fontStyle = FontStyle.Italic,
                        fontSize = 26.sp,
                        color = Ink
                    )
                )
                Text(
                    "Done",
                    style = TextStyle(fontSize = 15.sp, color = Sage, fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onDismiss() }
                )
            }

            Spacer(Modifier.height(24.dp))

            // Category list
            categories.forEach { category ->
                CategoryRow(
                    category = category,
                    onEdit = { editingCategory = category },
                    onDelete = { deletingCategory = category }
                )
                Spacer(Modifier.height(4.dp))
            }

            Spacer(Modifier.height(16.dp))

            // Add button
            Text(
                "+ Add Category",
                style = TextStyle(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = Sage
                ),
                modifier = Modifier
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { showAddDialog = true }
                    .padding(vertical = 8.dp)
            )

            Spacer(Modifier.height(40.dp))
        }
    }

    if (showAddDialog) {
        CategoryEditDialog(
            title = "New Category",
            initialName = "",
            initialIcon = "📋",
            initialColor = "#8B8B7A",
            onConfirm = { name, icon, color ->
                onAdd(name, icon, color)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }

    editingCategory?.let { cat ->
        CategoryEditDialog(
            title = "Edit Category",
            initialName = cat.name,
            initialIcon = cat.icon,
            initialColor = cat.color,
            onConfirm = { name, icon, color ->
                onUpdate(cat.copy(name = name, icon = icon, color = color))
                editingCategory = null
            },
            onDismiss = { editingCategory = null }
        )
    }

    deletingCategory?.let { cat ->
        AlertDialog(
            onDismissRequest = { deletingCategory = null },
            containerColor = Paper,
            title = {
                Text("Delete \"${cat.icon} ${cat.name}\"?",
                    style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Medium, color = Ink))
            },
            text = {
                Text("Entries in this category won't be deleted — they'll become uncategorized.",
                    style = TextStyle(fontSize = 14.sp, color = InkSoft))
            },
            confirmButton = {
                TextButton(onClick = { onDelete(cat.id); deletingCategory = null }) {
                    Text("Delete", color = MarginRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingCategory = null }) {
                    Text("Keep", color = InkSoft)
                }
            }
        )
    }
}

@Composable
private fun CategoryRow(
    category: Category,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val catColor = parseColor(category.color)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(catColor.copy(alpha = 0.08f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onEdit
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(category.icon, fontSize = 20.sp)
        Spacer(Modifier.width(10.dp))
        Text(
            category.name,
            style = TextStyle(fontSize = 16.sp, color = Ink),
            modifier = Modifier.weight(1f)
        )
        if (!category.isDefault) {
            Text(
                "✕",
                style = TextStyle(fontSize = 14.sp, color = InkSoft.copy(alpha = 0.4f)),
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDelete
                )
            )
            Spacer(Modifier.width(10.dp))
        }
        Text(
            "✏️",
            fontSize = 14.sp,
            modifier = Modifier.clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onEdit
            )
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryEditDialog(
    title: String,
    initialName: String,
    initialIcon: String,
    initialColor: String,
    onConfirm: (name: String, icon: String, color: String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var icon by remember { mutableStateOf(initialIcon) }
    var color by remember { mutableStateOf(initialColor) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Paper,
        title = {
            Text(title, style = TextStyle(
                fontWeight = FontWeight.Medium,
                fontStyle = FontStyle.Italic,
                fontSize = 20.sp,
                color = Ink
            ))
        },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("Category name", style = TextStyle(color = InkSoft.copy(alpha = 0.5f))) },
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

                Spacer(Modifier.height(16.dp))

                // Icon picker
                Text("Icon", style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp, color = InkSoft))
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Category.ICON_OPTIONS.forEach { (emoji, _) ->
                        val isSelected = emoji == icon
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) parseColor(color).copy(alpha = 0.2f) else Color.Transparent)
                                .border(
                                    1.dp,
                                    if (isSelected) parseColor(color) else RuleLine.copy(alpha = 0.5f),
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { icon = emoji },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(emoji, fontSize = 16.sp)
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Color picker
                Text("Color", style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp, color = InkSoft))
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Category.COLOR_OPTIONS.forEach { (hex, _) ->
                        val isSelected = hex == color
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(parseColor(hex))
                                .then(
                                    if (isSelected) Modifier.border(2.5.dp, Ink, CircleShape)
                                    else Modifier.border(1.dp, RuleLine.copy(alpha = 0.3f), CircleShape)
                                )
                                .clickable { color = hex }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name, icon, color) }, enabled = name.isNotBlank()) {
                Text("Save", color = if (name.isNotBlank()) Sage else InkSoft.copy(alpha = 0.3f))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = InkSoft)
            }
        }
    )
}
