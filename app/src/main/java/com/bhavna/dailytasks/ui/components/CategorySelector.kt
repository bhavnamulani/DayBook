package com.bhavna.dailytasks.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bhavna.dailytasks.Category
import com.bhavna.dailytasks.ui.theme.Ink
import com.bhavna.dailytasks.ui.theme.InkSoft
import com.bhavna.dailytasks.ui.theme.Paper
import com.bhavna.dailytasks.ui.theme.RuleLine

@Composable
fun CategorySelector(
    categories: List<Category>,
    selectedCategoryId: Long?,
    onSelect: (Long?) -> Unit,
    modifier: Modifier = Modifier,
    showAllOption: Boolean = true
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (showAllOption) {
            CategoryChip(
                icon = "📋",
                name = "All",
                isSelected = selectedCategoryId == null,
                color = null,
                onClick = { onSelect(null) }
            )
        }
        categories.forEach { category ->
            CategoryChip(
                icon = category.icon,
                name = category.name,
                isSelected = selectedCategoryId == category.id,
                color = category.color,
                onClick = { onSelect(category.id) }
            )
        }
    }
}

@Composable
fun CategoryChip(
    icon: String,
    name: String,
    isSelected: Boolean,
    color: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val chipColor = color?.let { parseColor(it) } ?: InkSoft
    val bgColor = if (isSelected) chipColor.copy(alpha = 0.15f) else Color.Transparent
    val borderColor = if (isSelected) chipColor.copy(alpha = 0.5f) else RuleLine
    val textColor = if (isSelected) Ink else InkSoft

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 14.sp)
            Spacer(Modifier.width(4.dp))
            Text(
                name,
                style = TextStyle(
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = textColor,
                    letterSpacing = 0.3.sp
                )
            )
        }
    }
}

fun parseColor(hex: String): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (e: Exception) {
        Color(0xFF8B8B7A)
    }
}
