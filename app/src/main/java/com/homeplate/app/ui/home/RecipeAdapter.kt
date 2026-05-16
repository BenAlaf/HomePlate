package com.homeplate.app.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.homeplate.app.R
import com.homeplate.app.data.model.Recipe
import com.homeplate.app.databinding.ItemRecipeBinding

class RecipeAdapter(
    private val onRecipeClick: (Recipe) -> Unit
) : ListAdapter<Pair<Recipe, Int>, RecipeAdapter.RecipeViewHolder>(RecipeDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeViewHolder {
        val binding = ItemRecipeBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return RecipeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecipeViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class RecipeViewHolder(
        private val binding: ItemRecipeBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Pair<Recipe, Int>) {
            val recipe = item.first
            val matchPercent = item.second

            binding.textTitle.text = recipe.title
            binding.textDescription.text = recipe.description
            binding.textMatch.text = "${matchPercent}% match"
            binding.textTime.text = "${recipe.getTotalTime()} min"
            binding.textServings.text = "${recipe.servings} servings"

            binding.imgRecipe.load(recipe.imageUrl) {
                crossfade(true)
                placeholder(R.drawable.ic_launcher_background)
                error(R.drawable.ic_launcher_background)
            }

            binding.root.setOnClickListener {
                onRecipeClick(recipe)
            }
        }
    }

    class RecipeDiffCallback : DiffUtil.ItemCallback<Pair<Recipe, Int>>() {
        override fun areItemsTheSame(
            oldItem: Pair<Recipe, Int>, newItem: Pair<Recipe, Int>
        ) = oldItem.first.id == newItem.first.id

        override fun areContentsTheSame(
            oldItem: Pair<Recipe, Int>, newItem: Pair<Recipe, Int>
        ) = oldItem == newItem
    }
}
