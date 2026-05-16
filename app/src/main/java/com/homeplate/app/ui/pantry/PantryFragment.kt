package com.homeplate.app.ui.pantry

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.homeplate.app.R
import com.homeplate.app.data.model.IngredientCategories
import com.homeplate.app.databinding.FragmentPantryBinding

class PantryFragment : Fragment() {

    private var _binding: FragmentPantryBinding? = null
    private val binding get() = _binding!!
    private val viewModel: PantryViewModel by viewModels()
    private lateinit var adapter: PantryAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPantryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupFab()
        observeData()
        viewModel.loadPantryItems()
    }

    private fun setupRecyclerView() {
        adapter = PantryAdapter { item ->
            viewModel.removeItem(item.id)
        }
        binding.recyclerPantry.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerPantry.adapter = adapter
    }

    private fun setupFab() {
        binding.fabAdd.setOnClickListener {
            showAddIngredientDialog()
        }
    }

    private fun observeData() {
        viewModel.pantryItems.observe(viewLifecycleOwner) { items ->
            adapter.submitList(items)
            binding.textCount.text = "(${items.size} items)"
            binding.textEmpty.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
            binding.recyclerPantry.visibility = if (items.isEmpty()) View.GONE else View.VISIBLE
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { msg ->
            if (!msg.isNullOrBlank()) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }
    }

    private fun showAddIngredientDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_ingredient, null)
        val editName = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.edit_ingredient_name)
        val editQuantity = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.edit_quantity)
        val dropdownCategory = dialogView.findViewById<AutoCompleteTextView>(R.id.dropdown_category)

        val categoryAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            IngredientCategories.categories
        )
        dropdownCategory.setAdapter(categoryAdapter)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Add Ingredient")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val name = editName.text.toString().trim()
                val quantity = editQuantity.text.toString().trim()
                val category = dropdownCategory.text.toString().trim()

                if (name.isNotEmpty()) {
                    viewModel.addItem(name, category, quantity)
                } else {
                    Toast.makeText(requireContext(), "Please enter ingredient name", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
