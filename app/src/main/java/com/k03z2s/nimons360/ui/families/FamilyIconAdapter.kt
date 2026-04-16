package com.k03z2s.nimons360.ui.families

import android.content.Context
import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.k03z2s.nimons360.R
import java.io.InputStream

class FamilyIconAdapter(
    private val context: Context,
    private val icons: List<String>,
    private val onIconSelected: (String) -> Unit
) : RecyclerView.Adapter<FamilyIconAdapter.ViewHolder>() {

    private var selectedIndex = -1

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivIcon: ImageView = view.findViewById(R.id.ivIcon)
        val vSelectionIndicator: View = view.findViewById(R.id.vSelectionIndicator)

        fun bind(iconPath: String, isSelected: Boolean, position: Int) {
            // Load from assets manually
            try {
                val ims: InputStream = context.assets.open(iconPath)
                val d = Drawable.createFromStream(ims, null)
                ivIcon.setImageDrawable(d)
                ims.close()
            } catch (ex: Exception) {
                ivIcon.setImageResource(R.drawable.ic_family_placeholder)
            }

            vSelectionIndicator.visibility = if (isSelected) View.VISIBLE else View.GONE

            itemView.setOnClickListener {
                if (selectedIndex != position) {
                    val oldIndex = selectedIndex
                    selectedIndex = position
                    notifyItemChanged(oldIndex)
                    notifyItemChanged(selectedIndex)
                    // URL format for API based on spec discussion. Default to file path here.
                    onIconSelected(iconPath)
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
