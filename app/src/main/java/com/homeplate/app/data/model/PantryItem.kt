package com.homeplate.app.data.model

data class PantryItem(
    val id: String = "",
    val name: String = "",
    val category: String = "",
    val quantity: String = "",
    val addedAt: Long = System.currentTimeMillis()
) {
    // No-arg constructor for Firestore
    constructor() : this("", "", "", "", 0L)
}

object IngredientCategories {
    val categories = listOf(
        "Vegetables",
        "Fruits",
        "Meat & Poultry",
        "Fish & Seafood",
        "Dairy & Eggs",
        "Grains & Pasta",
        "Spices & Herbs",
        "Oils & Sauces",
        "Canned & Preserved",
        "Baking",
        "Nuts & Seeds",
        "Other"
    )
}
