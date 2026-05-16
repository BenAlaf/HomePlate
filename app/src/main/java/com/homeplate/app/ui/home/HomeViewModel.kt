package com.homeplate.app.ui.home

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.homeplate.app.data.model.Recipe
import com.homeplate.app.data.repository.RecipeRepository

class HomeViewModel : ViewModel() {

    companion object {
        private const val TAG = "HomeViewModel"
    }

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val recipeRepository = RecipeRepository()

    private val _recipes = MutableLiveData<List<Pair<Recipe, Int>>>() // Recipe + match %
    val recipes: LiveData<List<Pair<Recipe, Int>>> = _recipes

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadRecipes() {
        _isLoading.value = true

        // Seed recipes if first time
        recipeRepository.seedRecipesIfNeeded()

        // Get user's pantry items
        val uid = auth.currentUser?.uid ?: return
        firestore.collection("users").document(uid)
            .collection("pantry")
            .get()
            .addOnSuccessListener { pantrySnapshot ->
                val pantryNames = pantrySnapshot.documents.mapNotNull { it.getString("name") }

                // Get all recipes and calculate match
                recipeRepository.getRecipes { recipes ->
                    val recipesWithMatch = recipes.map { recipe ->
                        val matchPercent = recipe.getMatchPercentage(pantryNames)
                        Pair(recipe, matchPercent)
                    }.sortedByDescending { it.second }

                    _recipes.value = recipesWithMatch
                    _isLoading.value = false
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to load pantry for match calculation", e)
                _isLoading.value = false
            }
    }
}
