package com.homeplate.app.ui.profile

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.homeplate.app.R
import com.homeplate.app.data.model.Recipe
import com.homeplate.app.databinding.FragmentProfileBinding
import com.homeplate.app.ui.home.RecipeAdapter

class ProfileFragment : Fragment() {

    companion object {
        private const val TAG = "ProfileFragment"
    }

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private lateinit var adapter: RecipeAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupProfile()
        setupRecyclerView()
        loadFavorites()

        binding.btnLogout.setOnClickListener {
            auth.signOut()
            findNavController().navigate(R.id.nav_login)
        }
    }

    private fun setupProfile() {
        val user = auth.currentUser
        binding.textName.text = user?.displayName ?: "User"
        binding.textEmail.text = user?.email ?: ""
    }

    private fun setupRecyclerView() {
        adapter = RecipeAdapter { recipe ->
            val bundle = Bundle().apply {
                putString("recipeId", recipe.id)
            }
            findNavController().navigate(R.id.nav_recipe_detail, bundle)
        }
        binding.recyclerFavorites.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerFavorites.adapter = adapter
    }

    private fun loadFavorites() {
        val uid = auth.currentUser?.uid ?: return
        firestore.collection("users").document(uid)
            .collection("favorites")
            .get()
            .addOnSuccessListener { favSnapshot ->
                val recipeIds = favSnapshot.documents.mapNotNull { it.getString("recipeId") }

                if (recipeIds.isEmpty()) {
                    binding.textNoFavorites.visibility = View.VISIBLE
                    return@addOnSuccessListener
                }

                // Load each favorite recipe
                val recipes = mutableListOf<Pair<Recipe, Int>>()
                var loaded = 0
                recipeIds.forEach { id ->
                    firestore.collection("recipes").document(id)
                        .get()
                        .addOnSuccessListener { doc ->
                            doc.toObject(Recipe::class.java)?.copy(id = doc.id)?.let {
                                recipes.add(Pair(it, 0))
                            }
                            loaded++
                            if (loaded == recipeIds.size) {
                                adapter.submitList(recipes)
                                binding.textNoFavorites.visibility =
                                    if (recipes.isEmpty()) View.VISIBLE else View.GONE
                            }
                        }
                        .addOnFailureListener { e ->
                            Log.e(TAG, "Failed to load favorite recipe $id", e)
                            loaded++
                        }
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to load favorites list", e)
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
