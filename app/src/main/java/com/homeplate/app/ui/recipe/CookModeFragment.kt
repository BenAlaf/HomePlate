package com.homeplate.app.ui.recipe

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.firebase.firestore.FirebaseFirestore
import com.homeplate.app.R
import com.homeplate.app.data.model.Recipe
import com.homeplate.app.databinding.FragmentCookModeBinding

class CookModeFragment : Fragment() {

    companion object {
        private const val TAG = "CookModeFragment"
    }

    private var _binding: FragmentCookModeBinding? = null
    private val binding get() = _binding!!
    private val firestore = FirebaseFirestore.getInstance()
    private var recipe: Recipe? = null
    private var currentStep = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCookModeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recipeId = arguments?.getString("recipeId") ?: return

        binding.btnClose.setOnClickListener { findNavController().popBackStack() }
        binding.btnNext.setOnClickListener { nextStep() }
        binding.btnPrevious.setOnClickListener { previousStep() }

        loadRecipe(recipeId)
    }

    private fun loadRecipe(recipeId: String) {
        firestore.collection("recipes").document(recipeId)
            .get()
            .addOnSuccessListener { doc ->
                recipe = doc.toObject(Recipe::class.java)?.copy(id = doc.id)
                recipe?.let {
                    binding.textRecipeTitle.text = it.title
                    buildProgressDots(it.steps.size)
                    displayStep()
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to load recipe $recipeId", e)
                Toast.makeText(requireContext(), "Couldn't load recipe: ${e.message}", Toast.LENGTH_LONG).show()
                findNavController().popBackStack()
            }
    }

    private fun displayStep() {
        val steps = recipe?.steps ?: return

        binding.textStepNumber.text = "%02d".format(currentStep + 1)
        binding.textStepTotal.text = "of ${steps.size}"
        binding.textStepInstruction.text = steps[currentStep]

        updateProgressDots()
        updateNextPreview(steps)

        binding.btnPrevious.isEnabled = currentStep > 0
        val isLast = currentStep == steps.size - 1
        binding.btnNext.text = if (isLast) "Finish" else "Next"
    }

    private fun buildProgressDots(count: Int) {
        binding.layoutProgressDots.removeAllViews()
        val dp = resources.displayMetrics.density
        repeat(count) {
            val dot = View(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(
                    (8 * dp).toInt(),
                    (8 * dp).toInt()
                ).apply { setMargins((4 * dp).toInt(), 0, (4 * dp).toInt(), 0) }
                background = resources.getDrawable(R.drawable.step_dot_inactive, null)
            }
            binding.layoutProgressDots.addView(dot)
        }
    }

    private fun updateProgressDots() {
        val dp = resources.displayMetrics.density
        val small = (8 * dp).toInt()
        val wide = (24 * dp).toInt()

        for (i in 0 until binding.layoutProgressDots.childCount) {
            val dot = binding.layoutProgressDots.getChildAt(i)
            val params = dot.layoutParams as LinearLayout.LayoutParams
            when {
                i < currentStep -> {
                    dot.background = resources.getDrawable(R.drawable.step_dot_completed, null)
                    params.width = small
                }
                i == currentStep -> {
                    dot.background = resources.getDrawable(R.drawable.step_dot_current, null)
                    params.width = wide
                }
                else -> {
                    dot.background = resources.getDrawable(R.drawable.step_dot_inactive, null)
                    params.width = small
                }
            }
            dot.layoutParams = params
        }
    }

    private fun updateNextPreview(steps: List<String>) {
        val nextIndex = currentStep + 1
        if (nextIndex < steps.size) {
            binding.layoutNextPreview.visibility = View.VISIBLE
            binding.textNextPreview.text = steps[nextIndex]
        } else {
            binding.layoutNextPreview.visibility = View.INVISIBLE
        }
    }

    private fun nextStep() {
        val steps = recipe?.steps ?: return
        if (currentStep < steps.size - 1) {
            currentStep++
            displayStep()
        } else {
            Toast.makeText(requireContext(), "Recipe complete! Enjoy your meal!", Toast.LENGTH_LONG).show()
            findNavController().popBackStack()
        }
    }

    private fun previousStep() {
        if (currentStep > 0) {
            currentStep--
            displayStep()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
