package com.example.hikedatabaseapp.ui.observation

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.hikedatabaseapp.databinding.ItemObservationBinding
import com.example.hikedatabaseapp.dat.Observation

class ObservationAdapter(
    private val onObservationAction: (Observation, String) -> Unit
) : ListAdapter<Observation, ObservationAdapter.ObservationViewHolder>(ObservationDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ObservationViewHolder {
        val binding = ItemObservationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ObservationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ObservationViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ObservationViewHolder(private val binding: ItemObservationBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(observation: Observation) {
            binding.tvObservation.text = observation.observation
            binding.tvTime.text = observation.timeOfObservation

            if (observation.additionalComments.isNotEmpty()) {
                binding.tvComments.text = observation.additionalComments
                binding.tvComments.visibility = View.VISIBLE
            } else {
                binding.tvComments.visibility = View.GONE
            }

            binding.root.setOnClickListener {
                onObservationAction(observation, "view")
            }

            binding.btnEdit.setOnClickListener {
                onObservationAction(observation, "edit")
            }

            binding.btnDelete.setOnClickListener {
                onObservationAction(observation, "delete")
            }
        }
    }

    class ObservationDiffCallback : DiffUtil.ItemCallback<Observation>() {
        override fun areItemsTheSame(oldItem: Observation, newItem: Observation): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Observation, newItem: Observation): Boolean {
            return oldItem == newItem
        }
    }
}