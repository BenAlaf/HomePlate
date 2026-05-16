package com.homeplate.app.ui.pantry

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.homeplate.app.data.model.PantryItem
import com.homeplate.app.databinding.ItemPantryBinding

class PantryAdapter(
    private val onDeleteClick: (PantryItem) -> Unit
) : ListAdapter<PantryItem, PantryAdapter.PantryViewHolder>(PantryDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PantryViewHolder {
        val binding = ItemPantryBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PantryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PantryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PantryViewHolder(
        private val binding: ItemPantryBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: PantryItem) {
            binding.textName.text = item.name
            binding.textCategory.text = item.category
            binding.textQuantity.text = item.quantity
            binding.btnDelete.setOnClickListener {
                onDeleteClick(item)
            }
        }
    }

    class PantryDiffCallback : DiffUtil.ItemCallback<PantryItem>() {
        override fun areItemsTheSame(oldItem: PantryItem, newItem: PantryItem) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: PantryItem, newItem: PantryItem) =
            oldItem == newItem
    }
}
