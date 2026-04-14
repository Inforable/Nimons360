package com.k03z2s.nimons360.ui.families

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.k03z2s.nimons360.R
import com.k03z2s.nimons360.databinding.ItemFamilyBinding
import com.k03z2s.nimons360.domain.model.FamilyUiItem

class FamiliesAdapter(
    private val onItemClick: (FamilyUiItem) -> Unit,
    private val onPinClick:  (FamilyUiItem) -> Unit
) : ListAdapter<FamilyUiItem, FamiliesAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(
        private val binding: ItemFamilyBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: FamilyUiItem) {
            binding.tvFamilyName.text = item.name

            Glide.with(binding.ivFamilyIcon)
                .load(item.iconUrl)
                .placeholder(R.drawable.ic_family_placeholder)
                .error(R.drawable.ic_family_placeholder)
                .into(binding.ivFamilyIcon)

            binding.btnPin.setImageResource(
                if (item.isPinned) R.drawable.ic_pin_filled
                else               R.drawable.ic_pin_outline
            )

            binding.btnPin.contentDescription = if (item.isPinned) {
                binding.root.context.getString(R.string.desc_unpin_family)
            } else {
                binding.root.context.getString(R.string.desc_pin_family)
            }

            binding.root.setOnClickListener { onItemClick(item) }

            binding.btnPin.setOnClickListener { onPinClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemFamilyBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class DiffCallback : DiffUtil.ItemCallback<FamilyUiItem>() {
        override fun areItemsTheSame(oldItem: FamilyUiItem, newItem: FamilyUiItem): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: FamilyUiItem, newItem: FamilyUiItem): Boolean =
            oldItem == newItem
    }
}