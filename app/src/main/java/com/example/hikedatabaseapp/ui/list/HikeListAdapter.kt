package com.example.hikedatabaseapp.ui.list

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.hikedatabaseapp.R
import com.example.hikedatabaseapp.dat.Hike
import com.example.hikedatabaseapp.databinding.ItemHikeBinding

class HikeListAdapter(
    private val onHikeClicked: (Hike) -> Unit
) : ListAdapter<Hike, HikeListAdapter.HikeViewHolder>(HikeDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HikeViewHolder {
        val binding = ItemHikeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HikeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HikeViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class HikeViewHolder(private val binding: ItemHikeBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(hike: Hike) {
            // Set text fields
            binding.tvHikeName.text = hike.name
            binding.tvLocation.text = hike.location
            binding.tvDate.text = hike.date
            binding.tvDifficulty.text = hike.difficulty

            // Load photo
            if (hike.photoPath.isNotEmpty()) {
                Glide.with(binding.root.context)
                    .load(hike.photoPath)
                    .placeholder(R.drawable.image_placeholder)
                    .into(binding.ivPhoto)
            } else {
                binding.ivPhoto.setImageResource(R.drawable.image_placeholder)
            }

            // Handle click
            binding.root.setOnClickListener {
                onHikeClicked(hike)
            }
        }
    }

    class HikeDiffCallback : DiffUtil.ItemCallback<Hike>() {
        override fun areItemsTheSame(oldItem: Hike, newItem: Hike) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Hike, newItem: Hike) = oldItem == newItem
    }
}
