package com.k03z2s.nimons360.ui.analytics

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.k03z2s.nimons360.databinding.ItemRecentLocationBinding

data class RecentLocation(
    val latitude: Double,
    val longitude: Double,
    val timeAgo: String,
    val colorHex: String
)

class RecentLocationsAdapter(
    private val locations: List<RecentLocation>
) : RecyclerView.Adapter<RecentLocationsAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemRecentLocationBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRecentLocationBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val loc = locations[position]
        holder.binding.tvCoordinates.text = "${String.format("%.4f", loc.latitude)}, ${String.format("%.4f", loc.longitude)}"
        holder.binding.tvTimeAgo.text = loc.timeAgo
        try {
            holder.binding.ivDotIndicator.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor(loc.colorHex))
        } catch (e: Exception) {
            holder.binding.ivDotIndicator.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.GRAY)
        }
    }

    override fun getItemCount(): Int = locations.size
}
