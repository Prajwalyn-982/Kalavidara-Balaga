package com.example.kalavidarabalaga.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.kalavidarabalaga.databinding.ItemGalleryImageBinding

class GalleryAdapter(
    private val imageUrls: List<String>
) : RecyclerView.Adapter<GalleryAdapter.GalleryViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup,
                                    viewType: Int): GalleryViewHolder {
        val binding = ItemGalleryImageBinding.inflate(
            LayoutInflater.from(parent.context), parent, false)
        return GalleryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GalleryViewHolder, position: Int) {
        holder.bind(imageUrls[position])
    }

    override fun getItemCount() = imageUrls.size

    inner class GalleryViewHolder(
        private val binding: ItemGalleryImageBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(url: String) {
            Glide.with(binding.root.context)
                .load(url)
                .transform(CenterCrop(), RoundedCorners(16))
                .placeholder(
                    com.example.kalavidarabalaga.R.drawable.bg_avatar_rounded)
                .error(
                    com.example.kalavidarabalaga.R.drawable.bg_avatar_rounded)
                .into(binding.ivGalleryImage)
        }
    }
}