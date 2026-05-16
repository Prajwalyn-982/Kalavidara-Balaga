package com.example.kalavidarabalaga.adapter

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.example.kalavidarabalaga.R
import com.example.kalavidarabalaga.databinding.ItemArtistCardBinding
import com.example.kalavidarabalaga.model.Troupe

class ArtistAdapter(
    private val onTroupeClick: (Troupe) -> Unit
) : ListAdapter<Troupe, ArtistAdapter.TroupeViewHolder>(TroupeDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TroupeViewHolder {
        val binding = ItemArtistCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return TroupeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TroupeViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TroupeViewHolder(
        private val binding: ItemArtistCardBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(troupe: Troupe) {
            binding.tvAvatarEmoji.text = troupe.emoji
            binding.tvTroupeName.text = troupe.name
            binding.tvArtType.text = troupe.artType
            binding.tvDistrict.text = "${troupe.district} District"
            binding.tvRating.text = "⭐ ${troupe.rating} · ${troupe.members} members"

            binding.root.setOnClickListener { onTroupeClick(troupe) }

            binding.btnInquire.setOnClickListener {
                val intent = Intent(Intent.ACTION_DIAL,
                    Uri.parse("tel:${troupe.phone}"))
                binding.root.context.startActivity(intent)
            }

            // Availability badge
            if (troupe.available) {
                binding.tvAvailability.text = "✓ Available"
                binding.tvAvailability.setBackgroundResource(R.drawable.bg_badge_teal)
                binding.tvAvailability.setTextColor(
                    binding.root.context.getColor(R.color.teal)
                )
            } else {
                binding.tvAvailability.text = "Booked"
                binding.tvAvailability.setBackgroundResource(R.drawable.bg_badge_grey)
                binding.tvAvailability.setTextColor(
                    binding.root.context.getColor(R.color.grey)
                )
            }

            // Add tag chips dynamically
            binding.chipGroupTags.removeAllViews()
            troupe.tags.forEach { tag ->
                val chip = Chip(binding.root.context).apply {
                    text = tag
                    textSize = 10f
                    isClickable = false
                    setChipBackgroundColorResource(R.color.gold_light)
                    setTextColor(binding.root.context.getColor(R.color.gold))
                }
                binding.chipGroupTags.addView(chip)
            }



        }
    }

    class TroupeDiffCallback : DiffUtil.ItemCallback<Troupe>() {
        override fun areItemsTheSame(oldItem: Troupe, newItem: Troupe) =
            oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Troupe, newItem: Troupe) =
            oldItem == newItem
    }
}