package com.k03z2s.nimons360.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.k03z2s.nimons360.R
import com.k03z2s.nimons360.databinding.ItemDiscoverFamilyBinding
import com.k03z2s.nimons360.domain.model.FamilyUiItem

class DiscoverFamiliesAdapter(
    private val onItemClick: (FamilyUiItem) -> Unit,
    private val onJoinClick: (FamilyUiItem) -> Unit
) : ListAdapter<FamilyUiItem, DiscoverFamiliesAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(
        private val binding: ItemDiscoverFamilyBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: FamilyUiItem) {
            binding.tvFamilyName.text = item.name

            Glide.with(binding.ivFamilyIcon)
                .load(item.iconUrl)
                .placeholder(R.drawable.ic_family)
                .error(R.drawable.ic_family)
                .into(binding.ivFamilyIcon)

            // Display member avatars
            displayMemberAvatars(item.memberNames, binding)

            binding.root.setOnClickListener { onItemClick(item) }
            binding.btnJoin.contentDescription = "Join ${item.name}"
            binding.btnJoin.setOnClickListener { onJoinClick(item) }
        }

        private fun displayMemberAvatars(memberNames: List<String>, binding: ItemDiscoverFamilyBinding) {
            binding.llMemberAvatars.removeAllViews()
            binding.llMemberAvatars.gravity = android.view.Gravity.CENTER_VERTICAL
            
            // Show max 3 avatars
            val displayCount = minOf(memberNames.size, 3)
            val avatarColors = listOf(
                R.color.avatar_blue,
                R.color.avatar_red,
                R.color.avatar_green,
                R.color.avatar_orange,
                R.color.avatar_purple
            )
            val avatarSizePx = android.util.TypedValue.applyDimension(
                android.util.TypedValue.COMPLEX_UNIT_DIP, 36f, binding.root.resources.displayMetrics
            ).toInt()
            
            for (i in 0 until displayCount) {
                val memberName = memberNames[i]
                val initial = memberName.firstOrNull()?.uppercase() ?: "?"
                val avatarTextView = android.widget.TextView(binding.root.context).apply {
                    layoutParams = ViewGroup.MarginLayoutParams(avatarSizePx, avatarSizePx).apply {
                        if (i > 0) marginStart = 3
                    }
                    text = initial
                    gravity = android.view.Gravity.CENTER
                    textSize = 13f
                    setTypeface(null, android.graphics.Typeface.BOLD)
                    setTextColor(binding.root.context.getColor(android.R.color.white))
                    
                    // Create circular background
                    val drawable = android.graphics.drawable.GradientDrawable().apply {
                        shape = android.graphics.drawable.GradientDrawable.OVAL
                        setColor(binding.root.context.getColor(avatarColors[i % avatarColors.size]))
                    }
                    background = drawable
                }
                binding.llMemberAvatars.addView(avatarTextView)
            }
            
            // Show overflow indicator if more than 3 members
            if (memberNames.size > 3) {
                val overflowView = android.widget.TextView(binding.root.context).apply {
                    layoutParams = ViewGroup.MarginLayoutParams(avatarSizePx, avatarSizePx).apply {
                        marginStart = 3
                    }
                    text = "+${memberNames.size - 3}"
                    gravity = android.view.Gravity.CENTER
                    textSize = 10f
                    setTypeface(null, android.graphics.Typeface.BOLD)
                    setTextColor(binding.root.context.getColor(R.color.primary_blue))
                    
                    // Create circular background
                    val drawable = android.graphics.drawable.GradientDrawable().apply {
                        shape = android.graphics.drawable.GradientDrawable.OVAL
                        setColor(binding.root.context.getColor(R.color.tab_inactive_bg))
                    }
                    background = drawable
                }
                binding.llMemberAvatars.addView(overflowView)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemDiscoverFamilyBinding.inflate(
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
