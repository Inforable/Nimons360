package com.k03z2s.nimons360.ui.families

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.k03z2s.nimons360.R
import com.k03z2s.nimons360.data.remote.model.FamilyMember

class FamilyMemberAdapter : ListAdapter<FamilyMember, FamilyMemberAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val tvMemberName: TextView = view.findViewById(R.id.tvMemberName)
        private val tvMemberEmail: TextView = view.findViewById(R.id.tvMemberEmail)

        fun bind(item: FamilyMember) {
            tvMemberName.text = item.fullName
            tvMemberEmail.text = item.email
            // Accessibility: announce the row as a single unit (name + email)
            itemView.contentDescription = itemView.context.getString(
                R.string.desc_family_member, item.fullName, item.email
            )
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_family_member, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class DiffCallback : DiffUtil.ItemCallback<FamilyMember>() {
        override fun areItemsTheSame(oldItem: FamilyMember, newItem: FamilyMember): Boolean {
            return oldItem.id == newItem.id || oldItem.email == newItem.email
        }

        override fun areContentsTheSame(oldItem: FamilyMember, newItem: FamilyMember): Boolean {
            return oldItem == newItem
        }
    }
}
