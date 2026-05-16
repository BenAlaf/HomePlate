package com.homeplate.app.data.model

data class Recipe(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val imageUrl: String = "",
    val ingredients: List<String> = emptyList(),
    val steps: List<String> = emptyList(),
    val prepTime: Int = 0,
    val cookTime: Int = 0,
    val servings: Int = 0,
    val category: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val isCommunity: Boolean = false,
    val likes: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) {
    constructor() : this("", "", "", "", emptyList(), emptyList(), 0, 0, 0, "", "", "", false, 0, 0L)

    fun getMatchPercentage(pantryItems: List<String>): Int {
        if (ingredients.isEmpty()) return 0
        val pantryLower = pantryItems.map { it.lowercase() }
        val matched = ingredients.count { ingredient ->
            pantryLower.any { pantryItem ->
                pantryItem.contains(ingredient.lowercase()) ||
                ingredient.lowercase().contains(pantryItem)
            }
        }
        return (matched * 100) / ingredients.size
    }

    fun getTotalTime(): Int = prepTime + cookTime
}
