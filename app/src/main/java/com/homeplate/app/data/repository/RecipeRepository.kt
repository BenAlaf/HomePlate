package com.homeplate.app.data.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.homeplate.app.data.model.Recipe

class RecipeRepository {

    companion object {
        private const val TAG = "RecipeRepository"
    }

    private val firestore = FirebaseFirestore.getInstance()
    private val recipesCollection = firestore.collection("recipes")

    fun seedRecipesIfNeeded() {
        recipesCollection.limit(1).get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.isEmpty) {
                    seedRecipes()
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to check seed status", e)
            }
    }

    private fun seedRecipes() {
        val recipes = listOf(
            Recipe(
                title = "Classic Pasta Aglio e Olio",
                description = "A simple yet flavorful Italian pasta dish with garlic and olive oil.",
                imageUrl = "https://images.unsplash.com/photo-1621996346565-e3dbc646d9a9?w=400",
                ingredients = listOf("pasta", "garlic", "olive oil", "red pepper flakes", "parsley", "parmesan"),
                steps = listOf(
                    "Boil pasta in salted water until al dente.",
                    "Slice garlic thinly and sauté in olive oil on low heat.",
                    "Add red pepper flakes to the garlic oil.",
                    "Toss drained pasta with the garlic oil.",
                    "Garnish with fresh parsley and parmesan."
                ),
                prepTime = 5, cookTime = 15, servings = 2,
                category = "Pasta", authorName = "HomePlate"
            ),
            Recipe(
                title = "Chicken Stir Fry",
                description = "Quick and healthy stir fry with chicken and fresh vegetables.",
                imageUrl = "https://images.unsplash.com/photo-1603133872878-684f208fb84b?w=400",
                ingredients = listOf("chicken breast", "bell pepper", "onion", "soy sauce", "garlic", "ginger", "rice", "oil"),
                steps = listOf(
                    "Cut chicken into bite-sized pieces and season with salt.",
                    "Cook rice according to package instructions.",
                    "Heat oil in a wok or large pan over high heat.",
                    "Stir fry chicken until golden, then remove.",
                    "Stir fry vegetables for 2-3 minutes.",
                    "Return chicken, add soy sauce and ginger.",
                    "Serve over rice."
                ),
                prepTime = 10, cookTime = 15, servings = 3,
                category = "Main Course", authorName = "HomePlate"
            ),
            Recipe(
                title = "Tomato Basil Soup",
                description = "Creamy homemade tomato soup with fresh basil.",
                imageUrl = "https://images.unsplash.com/photo-1547592166-23ac45744acd?w=400",
                ingredients = listOf("tomatoes", "onion", "garlic", "basil", "olive oil", "salt", "pepper", "cream"),
                steps = listOf(
                    "Dice onion and mince garlic.",
                    "Sauté onion and garlic in olive oil until soft.",
                    "Add chopped tomatoes and cook for 15 minutes.",
                    "Blend the soup until smooth.",
                    "Stir in cream and fresh basil.",
                    "Season with salt and pepper to taste."
                ),
                prepTime = 10, cookTime = 25, servings = 4,
                category = "Soup", authorName = "HomePlate"
            ),
            Recipe(
                title = "Egg Fried Rice",
                description = "Simple and satisfying fried rice using leftover rice.",
                imageUrl = "https://images.unsplash.com/photo-1603133872878-684f208fb84b?w=400",
                ingredients = listOf("rice", "eggs", "soy sauce", "green onion", "garlic", "oil", "sesame oil"),
                steps = listOf(
                    "Beat eggs and scramble in a hot oiled pan. Set aside.",
                    "Stir fry garlic in oil for 30 seconds.",
                    "Add cold rice and stir fry on high heat for 3 minutes.",
                    "Add soy sauce and mix well.",
                    "Return scrambled eggs and toss together.",
                    "Drizzle sesame oil and top with green onions."
                ),
                prepTime = 5, cookTime = 10, servings = 2,
                category = "Main Course", authorName = "HomePlate"
            ),
            Recipe(
                title = "Greek Salad",
                description = "Fresh Mediterranean salad with feta and olives.",
                imageUrl = "https://images.unsplash.com/photo-1540189549336-e6e99c3679fe?w=400",
                ingredients = listOf("cucumber", "tomatoes", "red onion", "feta cheese", "olives", "olive oil", "oregano", "lemon"),
                steps = listOf(
                    "Chop cucumber, tomatoes, and red onion into chunks.",
                    "Add olives and crumbled feta cheese.",
                    "Drizzle with olive oil and lemon juice.",
                    "Sprinkle oregano and toss gently.",
                    "Serve immediately."
                ),
                prepTime = 10, cookTime = 0, servings = 2,
                category = "Salad", authorName = "HomePlate"
            ),
            Recipe(
                title = "Banana Pancakes",
                description = "Fluffy pancakes made with ripe bananas - perfect breakfast.",
                imageUrl = "https://images.unsplash.com/photo-1567620905732-2d1ec7ab7445?w=400",
                ingredients = listOf("banana", "eggs", "flour", "milk", "sugar", "baking powder", "butter"),
                steps = listOf(
                    "Mash bananas in a bowl.",
                    "Add eggs, milk, and mix well.",
                    "Combine flour, sugar, and baking powder. Add to wet mix.",
                    "Heat butter in a pan over medium heat.",
                    "Pour batter and cook until bubbles form, then flip.",
                    "Serve with honey or maple syrup."
                ),
                prepTime = 5, cookTime = 15, servings = 4,
                category = "Breakfast", authorName = "HomePlate"
            ),
            Recipe(
                title = "Garlic Butter Shrimp",
                description = "Succulent shrimp in a rich garlic butter sauce.",
                imageUrl = "https://images.unsplash.com/photo-1565557623262-b51c2513a641?w=400",
                ingredients = listOf("shrimp", "garlic", "butter", "lemon", "parsley", "salt", "pepper"),
                steps = listOf(
                    "Clean and devein shrimp.",
                    "Melt butter in a pan over medium heat.",
                    "Add minced garlic and cook for 1 minute.",
                    "Add shrimp and cook 2-3 minutes per side.",
                    "Squeeze lemon juice over shrimp.",
                    "Garnish with fresh parsley and serve."
                ),
                prepTime = 10, cookTime = 10, servings = 2,
                category = "Seafood", authorName = "HomePlate"
            ),
            Recipe(
                title = "Vegetable Omelette",
                description = "A hearty omelette loaded with fresh vegetables.",
                imageUrl = "https://images.unsplash.com/photo-1510693206972-df098062cb71?w=400",
                ingredients = listOf("eggs", "bell pepper", "onion", "tomatoes", "mushrooms", "cheese", "salt", "pepper", "butter"),
                steps = listOf(
                    "Beat eggs with salt and pepper.",
                    "Dice all vegetables into small pieces.",
                    "Sauté vegetables in butter for 3 minutes.",
                    "Pour eggs over vegetables.",
                    "Cook on low until edges set, add cheese.",
                    "Fold in half and cook 1 more minute."
                ),
                prepTime = 5, cookTime = 10, servings = 1,
                category = "Breakfast", authorName = "HomePlate"
            )
        )

        recipes.forEach { recipe ->
            recipesCollection.add(recipe)
                .addOnFailureListener { e ->
                    Log.e(TAG, "Failed to seed recipe '${recipe.title}'", e)
                }
        }
    }

    fun getRecipes(onResult: (List<Recipe>) -> Unit) {
        recipesCollection.get()
            .addOnSuccessListener { snapshot ->
                val recipes = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Recipe::class.java)?.copy(id = doc.id)
                }
                onResult(recipes)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to fetch recipes", e)
                onResult(emptyList())
            }
    }
}
