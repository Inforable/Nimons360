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
            binding.ivFamilyIcon.contentDescription =
                binding.root.context.getString(R.string.desc_family_icon_named, item.name)
            // Unique label per row so Join buttons aren't all announced identically
            binding.btnJoin.contentDescription =
                binding.root.context.getString(R.string.desc_join_family, item.name)

            // Display member avatars
            displayMemberAvatars(item.memberNames, binding)

            binding.root.setOnClickListener { onItemClick(item) }
            binding.btnJoin.setOnClickListener { onJoinClick(item) }
        }

        private fun displayMemberAvatars(memberNames: List<String>, binding: ItemDiscoverFamilyBinding) {
            binding.llMemberAvatars.removeAllViews()
            binding.llMemberAvatars.gravity = android.view.Gravity.CENTER
            // Decorative avatar strip: don't announce individual initials to TalkBack
            binding.llMemberAvatars.importantForAccessibility =
                android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
            
            // Show max 3 avatars
            val displayCount = minOf(memberNames.size, 3)
            val avatarColors = arrayOf(
                R.color.avatar_blue,
                R.color.avatar_red,
                R.color.avatar_green,
                R.color.avatar_orange,
                R.color.avatar_purple
            )
            val avatarSize = 44
            val context = binding.root.context
            
            for (i in 0 until displayCount) {
                val memberName = memberNames[i]
                val initial = memberName.firstOrNull()?.uppercase() ?: "?"
                val marginStartDp = if (i > 0) 5 else 0
                
                val avatarView = android.widget.TextView(context).apply {
                    layoutParams = ViewGroup.MarginLayoutParams(avatarSize, avatarSize).apply {
                        marginStart = marginStartDp.dpToPx()
                    }
                    text = initial
                    gravity = android.view.Gravity.CENTER
                    // Autosize so the initial scales within the fixed circle (no clip at large font scale)
                    setAutoSizeTextTypeUniformWithConfiguration(6, 9, 1, android.util.TypedValue.COMPLEX_UNIT_SP)
                    setTypeface(null, android.graphics.Typeface.BOLD)
                    setTextColor(context.getColor(android.R.color.white))
                    
                    background = createCircleDrawable(
                        context.getColor(avatarColors[i % avatarColors.size])
                    )
                }
                binding.llMemberAvatars.addView(avatarView)
            }
            
            // Show overflow indicator if more than 3 members
            if (memberNames.size > 3) {
                val overflowView = android.widget.TextView(context).apply {
                    layoutParams = ViewGroup.MarginLayoutParams(avatarSize, avatarSize).apply {
                        marginStart = 5.dpToPx()
                    }
                    text = "+${memberNames.size - 3}"
                    gravity = android.view.Gravity.CENTER
                    setAutoSizeTextTypeUniformWithConfiguration(5, 7, 1, android.util.TypedValue.COMPLEX_UNIT_SP)
                    setTypeface(null, android.graphics.Typeface.BOLD)
                    setTextColor(context.getColor(R.color.primary_blue))
                    background = createCircleDrawable(context.getColor(R.color.tab_inactive_bg))
                }
                binding.llMemberAvatars.addView(overflowView)
            }
        }

        private fun createCircleDrawable(color: Int): android.graphics.drawable.GradientDrawable {
            return android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.OVAL
                setColor(color)
            }
        }

        private fun Int.dpToPx(): Int {
            return (this * binding.root.context.resources.displayMetrics.density).toInt()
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