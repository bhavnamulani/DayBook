package com.bhavna.dailytasks

data class Category(
    val id: Long,
    val name: String,
    val icon: String,
    val color: String,
    val isDefault: Boolean
) {
    companion object {
        val ICON_OPTIONS = listOf(
            "🏢" to "Office",
            "🏠" to "Home",
            "🛒" to "Market",
            "👤" to "Personal",
            "💡" to "Ideas",
            "🧳" to "Travel",
            "🍽️" to "Food",
            "💪" to "Health",
            "💰" to "Finance",
            "📚" to "Study",
            "👨‍👩‍👧" to "Family",
            "📋" to "Other"
        )

        val COLOR_OPTIONS = listOf(
            "#C2868A" to "Dusty Rose",
            "#8B7EB8" to "Lavender",
            "#D4A574" to "Peach",
            "#6E8A6A" to "Sage",
            "#7BA0C4" to "Soft Blue",
            "#C4A94D" to "Warm Yellow",
            "#9B7B8E" to "Mauve",
            "#8B8B7A" to "Neutral"
        )
    }
}
