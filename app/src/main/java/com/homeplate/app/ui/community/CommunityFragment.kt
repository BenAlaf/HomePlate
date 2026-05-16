package com.homeplate.app.ui.community

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import com.homeplate.app.R
import com.homeplate.app.data.model.Recipe
import com.homeplate.app.databinding.FragmentCommunityBinding
import com.homeplate.app.ui.home.RecipeAdapter

class CommunityFragment : Fragment() {

    private var _binding: FragmentCommunityBinding? = null
    private val binding get() = _binding!!
    private val firestore = FirebaseFirestore.getInstance()
    private lateinit var adapter: RecipeAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCommunityBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        loadCommunityRecipes()

        binding.fabUpload.setOnClickListener {
            findNavController().navigate(R.id.nav_upload_recipe)
        }
    }

    private fun setupRecyclerView() {
        adapter = RecipeAdapter { recipe ->
            val bundle = Bundle().apply {
                putString("recipeId", recipe.id)
            }
            findNavController().navigate(R.id.nav_recipe_detail, bundle)
        }
        binding.recyclerCommunity.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerCommunity.adapter = adapter
    }

    private fun loadCommunityRecipes() {
        binding.progressBar.visibility = View.VISIBLE
        // Firestore strips the "is" prefix from Kotlin boolean properties on serialization,
        // so the field is stored as "community" in the document, not "isCommunity".
        firestore.collection("recipes")
            .whereEqualTo("community", true)
            .get()
            .addOnSuccessListener { snapshot ->
                binding.progressBar.visibility = View.GONE
                val recipes = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Recipe::class.java)?.copy(id = doc.id)
                }
                    .sortedByDescending { it.createdAt }
                    .map { Pair(it, 0) }
                adapter.submitList(recipes)
            }
            .addOnFailureListener { e ->
                binding.progressBar.visibility = View.GONE
                Log.e("CommunityFragment", "Failed to load community recipes", e)
                Toast.makeText(requireContext(), "Couldn't load: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
