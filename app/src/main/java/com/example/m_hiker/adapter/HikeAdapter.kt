package com.example.m_hiker.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.m_hiker.R
import com.example.m_hiker.model.Hike

class HikeAdapter(
    private val onItemClick: (Hike) -> Unit,
    private val onDeleteClick: (Hike) -> Unit
) : ListAdapter<Hike, HikeAdapter.HikeViewHolder>(HikeDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HikeViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_hike, parent, false)
        return HikeViewHolder(view)
    }

    override fun onBindViewHolder(holder: HikeViewHolder, position: Int) {
        val hike = getItem(position)
        holder.bind(hike)
    }

    inner class HikeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvHikeName: TextView = itemView.findViewById(R.id.tvHikeName)
        private val tvHikeLocation: TextView = itemView.findViewById(R.id.tvHikeLocation)
        private val tvHikeDate: TextView = itemView.findViewById(R.id.tvHikeDate)
        private val btnDeleteHike: Button = itemView.findViewById(R.id.btnDeleteHike)

        fun bind(hike: Hike) {
            tvHikeName.text = hike.name
            tvHikeLocation.text = hike.location
            tvHikeDate.text = hike.date

            itemView.setOnClickListener { onItemClick(hike) }
            btnDeleteHike.setOnClickListener { onDeleteClick(hike) }
        }
    }
}

class HikeDiffCallback : DiffUtil.ItemCallback<Hike>() {
    override fun areItemsTheSame(oldItem: Hike, newItem: Hike): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: Hike, newItem: Hike): Boolean {
        return oldItem == newItem
    }
}