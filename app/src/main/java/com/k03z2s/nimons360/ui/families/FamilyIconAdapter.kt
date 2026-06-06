package com.k03z2s.nimons360.ui.families

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.k03z2s.nimons360.R

class FamilyIconAdapter(
    private val context: Context,
    private val icons: List<String>,
    private val onIconSelected: (String) -> Unit
) : RecyclerView.Adapter<FamilyIconAdapter.ViewHolder>() {

    private var selectedIndex = -1

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivIcon: ImageView = view.findViewById(R.id.ivIcon)
        val vSelectionIndicator: View = view.findViewById(R.id.vSelectionIndicator)

        fun bind(iconFileName: String, isSelected: Boolean, position: Int) {
            val iconUrl = "https://mad.labpro.hmif.dev/assets/$iconFileName"
            
            Glide.with(context)
                .load(iconUrl)
                .centerInside()
                .into(ivIcon)

            vSelectionIndicator.visibility = if (isSelected) View.VISIBLE else View.GONE

            // Accessibility: give each grid item a readable label and selection state
            itemView.contentDescription =
                context.getString(R.string.desc_family_icon_option, position + 1)
            itemView.isSelected = isSelected

            itemView.setOnClickListener {
                if (selectedIndex != position) {
                    val oldIndex = selectedIndex
                    selectedIndex = position
                    notifyItemChanged(oldIndex)
                    notifyItemChanged(selectedIndex)
                    onIconSelected(iconUrl)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_family_icon, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(icons[position], position == selectedIndex, position)
    }

    override fun getItemCount(): Int = icons.size
}
