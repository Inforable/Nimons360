package com.k03z2s.nimons360.ui.families

import android.view.ViewGroup
import android.view.LayoutInflater
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.k03z2s.nimons360.databinding.ItemFamilyBinding
import com.k03z2s.nimons360.R
import com.k03z2s.nimons360.domain.model.FamilyUiItem


class FamiliesAdapter(
    private val onItemClick: (FamilyUiItem) -> Unit,
    private val onPinClick: (FamilyUiItem) -> Unit
) : ListAdapter<FamilyUiItem, FamiliesAdapter.ViewHolder>(DiffCallback()) {

    class ViewHolder(val binding: ItemFamilyBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        holder.binding.apply {
            tvFamilyName.text = item.name
            Glide.with(ivFamilyIcon).load(item.iconUrl).into(ivFamilyIcon)
            btnPin.setImageResource(
                if (item.isPinned) R.drawable.ic_pin_filled else R.drawable.ic_pin_outline
            )
            btnPin.setOnClickListener { onPinClick(item) }
            root.setOnClickListener { onItemClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemFamilyBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    class DiffCallback : DiffUtil.ItemCallback<FamilyUiItem>() {
        override fun areItemsTheSame(old: FamilyUiItem, new: FamilyUiItem) = old.id == new.id
        override fun areContentsTheSame(old: FamilyUiItem, new: FamilyUiItem) = old == new
    }
}