package com.homeplate.app.ui.recipe

import android.graphics.Typeface
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import coil.load
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.homeplate.app.R
import com.homeplate.app.data.model.Recipe
import com.homeplate.app.databinding.FragmentRecipeDetailBinding

class RecipeDetailFragment : Fragment() {

    companion object {
        private const val TAG = "RecipeDetailFragment"
    }

    private var _binding: FragmentRecipeDetailBinding? = null
    private val binding get() = _binding!!
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var recipe: Recipe? = null
    private var isFavorite = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecipeDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recipeId = arguments?.getString("recipeId") ?: return

        binding.btnBack.setOnClickListener { findNavController().popBackStack() }

        loadRecipe(recipeId)
        checkFavorite(recipeId)
    }

    private fun loadRecipe(recipeId: String) {
        firestore.collection("recipes").document(recipeId)
            .get()
            .addOnSuccessListener { doc ->
                recipe = doc.toObject(Recipe::class.java)?.copy(id = doc.id)
                recipe?.let { displayRecipe(it) }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to load recipe $recipeId", e)
                Toast.makeText(requireContext(), "Couldn't load recipe: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun displayRecipe(recipe: Recipe) {
        binding.textTitle.text = recipe.title
        binding.textDescription.text = recipe.description
        binding.textAuthor.text = "by ${recipe.authorName}"
        binding.textTime.text = "${recipe.getTotalTime()} min"
        binding.textServings.text = "${recipe.servings} servings"

        if (recipe.category.isNotBlank()) {
            binding.textCategory.text = recipe.category
            binding.textCategory.visibility = View.VISIBLE
        } else {
            binding.textCategory.visibility = View.GONE
        }

        binding.textIngredientsCount.text = "${recipe.ingredients.size} items"
        binding.textStepsCount.text = "${recipe.steps.size} steps"

        binding.imgRecipe.load(recipe.imageUrl) {
            crossfade(true)
            placeholder(R.drawable.ic_launcher_background)
        }

        loadPantryAndShowMatch(recipe)
        renderIngredients(recipe.ingredients)
        renderSteps(recipe.steps)

        binding.btnCookMode.setOnClickListener {
            val bundle = Bundle().apply { putString("recipeId", recipe.id) }
            findNavController().navigate(R.id.nav_cook_mode, bundle)
        }

        binding.btnFavorite.setOnClickListener { toggleFavorite(recipe.id) }
    }

    private fun renderIngredients(ingredients: List<String>) {
        binding.layoutIngredients.removeAllViews()
        val dp = resources.displayMetrics.density
        ingredients.forEach { ingredient ->
            val row = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, (4 * dp).toInt(), 0, (4 * dp).toInt()) }
            }

            val dot = View(requireContext()).apply {
                background = resources.getDrawable(R.drawable.ingredient_dot, null)
                layoutParams = LinearLayout.LayoutParams((8 * dp).toInt(), (8 * dp).toInt())
            }

            val text = TextView(requireContext()).apply {
                text = ingredient.replaceFirstChar { it.uppercase() }
                textSize = 15f
                setTextColor(resources.getColor(R.color.on_background, null))
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                ).apply { setMargins((14 * dp).toInt(), 0, 0, 0) }
            }

            row.addView(dot)
            row.addView(text)
            binding.layoutIngredients.addView(row)
        }
    }

    private fun renderSteps(steps: List<String>) {
        binding.layoutSteps.removeAllViews()
        val dp = resources.displayMetrics.density

        steps.forEachIndexed { index, step ->
            val card = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.HORIZONTAL
                background = resources.getDrawable(R.drawable.step_card_bg, null)
                setPadding(
                    (14 * dp).toInt(), (14 * dp).toInt(),
                    (16 * dp).toInt(), (14 * dp).toInt()
                )
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, (6 * dp).toInt(), 0, (6 * dp).toInt()) }
            }

            val circle = FrameLayout(requireContext()).apply {
                background = resources.getDrawable(R.drawable.step_number_circle, null)
                layoutParams = LinearLayout.LayoutParams((36 * dp).toInt(), (36 * dp).toInt())
            }
            val number = TextView(requireContext()).apply {
                text = "${index + 1}"
                textSize = 15f
                setTextColor(resources.getColor(R.color.white, null))
                setTypeface(typeface, Typeface.BOLD)
                gravity = Gravity.CENTER
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
            }
            circle.addView(number)

            val stepText = TextView(requireContext()).apply {
                text = step
                textSize = 15f
                setLineSpacing((2 * dp), 1f)
                setTextColor(resources.getColor(R.color.on_background, null))
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                ).apply {
                    setMargins((14 * dp).toInt(), 0, 0, 0)
                    gravity = Gravity.CENTER_VERTICAL
                }
            }

            card.addView(circle)
            card.addView(stepText)
            binding.layoutSteps.addView(card)
        }
    }

    private fun loadPantryAndShowMatch(recipe: Recipe) {
        val uid = auth.currentUser?.uid ?: return
        firestore.collection("users").document(uid)
            .collection("pantry")
            .get()
            .addOnSuccessListener { snapshot ->
                val pantryNames = snapshot.documents.mapNotNull { it.getString("name") }
                val match = recipe.getMatchPercentage(pantryNames)
                binding.textMatch.text = "${match}% match"
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to load pantry for match", e)
            }
    }

    private fun checkFavorite(recipeId: String) {
        val uid = auth.currentUser?.uid ?: return
        firestore.collection("users").document(uid)
            .collection("favorites").document(recipeId)
            .get()
            .addOnSuccessListener { doc ->
                isFavorite = doc.exists()
                updateFavoriteIcon()
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to check favorite status", e)
            }
    }

    private fun toggleFavorite(recipeId: String) {
        val uid = auth.currentUser?.uid ?: return
        val favRef = firestore.collection("users").document(uid)
            .collection("favorites").document(recipeId)

        if (isFavorite) {
            favRef.delete()
                .addOnSuccessListener {
                    isFavorite = false
                    updateFavoriteIcon()
                    Toast.makeText(requireContext(), "Removed from favorites", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { e ->
                    Log.e(TAG, "Failed to remove favorite", e)
                    Toast.makeText(requireContext(), "Couldn't update favorite: ${e.message}", Toast.LENGTH_LONG).show()
                }
        } else {
            favRef.set(hashMapOf("recipeId" to recipeId, "addedAt" to System.currentTimeMillis()))
                .addOnSuccessListener {
                    isFavorite = true
                    updateFavoriteIcon()
                    Toast.makeText(requireContext(), "Added to favorites", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { e ->
                    Log.e(TAG, "Failed to add favorite", e)
                    Toast.makeText(requireContext(), "Couldn't update favorite: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }
    }

    private fun updateFavoriteIcon() {
        binding.btnFavorite.setImageResource(
            if (isFavorite) R.drawable.ic_heart_filled
            else R.drawable.ic_heart_outline
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
