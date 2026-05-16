package com.homeplate.app.ui.community

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.homeplate.app.data.model.Recipe
import com.homeplate.app.databinding.FragmentUploadRecipeBinding

class UploadRecipeFragment : Fragment() {

    private var _binding: FragmentUploadRecipeBinding? = null
    private val binding get() = _binding!!
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()
    private var selectedImageUri: Uri? = null

    private val imagePicker = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            selectedImageUri = it
            binding.imgPreview.setImageURI(it)
            binding.imgPreview.visibility = View.VISIBLE
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUploadRecipeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSelectImage.setOnClickListener {
            imagePicker.launch("image/*")
        }

        binding.btnUpload.setOnClickListener {
            uploadRecipe()
        }
    }

    private fun uploadRecipe() {
        val title = binding.editTitle.text.toString().trim()
        val description = binding.editDescription.text.toString().trim()
        val ingredientsText = binding.editIngredients.text.toString().trim()
        val stepsText = binding.editSteps.text.toString().trim()
        val prepTime = binding.editPrepTime.text.toString().toIntOrNull() ?: 0
        val cookTime = binding.editCookTime.text.toString().toIntOrNull() ?: 0
        val servings = binding.editServings.text.toString().toIntOrNull() ?: 0

        if (title.isEmpty() || ingredientsText.isEmpty() || stepsText.isEmpty()) {
            Toast.makeText(requireContext(), "Please fill in title, ingredients, and steps", Toast.LENGTH_SHORT).show()
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.btnUpload.isEnabled = false

        val ingredients = ingredientsText.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
        val steps = stepsText.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
        val user = auth.currentUser

        if (selectedImageUri != null) {
            // Upload image first
            val imageRef = storage.reference.child("recipe_images/${System.currentTimeMillis()}.jpg")
            imageRef.putFile(selectedImageUri!!)
                .addOnSuccessListener {
                    imageRef.downloadUrl.addOnSuccessListener { downloadUrl ->
                        saveRecipe(title, description, ingredients, steps, prepTime, cookTime, servings, downloadUrl.toString())
                    }
                }
                .addOnFailureListener {
                    saveRecipe(title, description, ingredients, steps, prepTime, cookTime, servings, "")
                }
        } else {
            saveRecipe(title, description, ingredients, steps, prepTime, cookTime, servings, "")
        }
    }

    private fun saveRecipe(
        title: String, description: String,
        ingredients: List<String>, steps: List<String>,
        prepTime: Int, cookTime: Int, servings: Int, imageUrl: String
    ) {
        val user = auth.currentUser ?: return
        val recipe = Recipe(
            title = title,
            description = description,
            imageUrl = imageUrl,
            ingredients = ingredients,
            steps = steps,
            prepTime = prepTime,
            cookTime = cookTime,
            servings = servings,
            category = "Community",
            authorId = user.uid,
            authorName = user.displayName ?: "Anonymous",
            isCommunity = true
        )

        firestore.collection("recipes").add(recipe)
            .addOnSuccessListener {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(requireContext(), "Recipe shared!", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
            .addOnFailureListener { e ->
                binding.progressBar.visibility = View.GONE
                binding.btnUpload.isEnabled = true
                Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
