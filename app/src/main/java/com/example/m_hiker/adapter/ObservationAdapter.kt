package com.example.m_hiker.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.m_hiker.R
import com.example.m_hiker.model.Observation

class ObservationAdapter(
    private var observations: List<Observation>,
    private val onEditClick: (Observation) -> Unit,
    private val onDeleteClick: (Observation) -> Unit
) : RecyclerView.Adapter<ObservationAdapter.ObservationViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ObservationViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_observation, parent, false)
        return ObservationViewHolder(view)
    }

    override fun onBindViewHolder(holder: ObservationViewHolder, position: Int) {
        val observation = observations[position]
        holder.bind(observation)
    }

    override fun getItemCount(): Int = observations.size

    fun updateObservations(newObservations: List<Observation>) {
        observations = newObservations
        notifyDataSetChanged()
    }

    inner class ObservationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvObservationText: TextView = itemView.findViewById(R.id.tvObservationText)
        private val tvObservationTime: TextView = itemView.findViewById(R.id.tvObservationTime)
        private val tvObservationComment: TextView = itemView.findViewById(R.id.tvObservationComment)
        private val btnEditObservation: Button = itemView.findViewById(R.id.btnEditObservation)
        private val btnDeleteObservation: Button = itemView.findViewById(R.id.btnDeleteObservation)

        fun bind(observation: Observation) {
            tvObservationText.text = observation.text
            tvObservationTime.text = observation.time
            tvObservationComment.text = observation.comment

            btnEditObservation.setOnClickListener { onEditClick(observation) }
            btnDeleteObservation.setOnClickListener { onDeleteClick(observation) }
        }
    }
}