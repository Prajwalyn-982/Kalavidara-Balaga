package com.example.kalavidarabalaga.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.kalavidarabalaga.databinding.ItemPledgeCardBinding
import com.example.kalavidarabalaga.model.Pledge
import java.text.NumberFormat
import java.util.Locale

class PledgeAdapter : ListAdapter<Pledge,
        PledgeAdapter.PledgeViewHolder>(PledgeDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup,
                                    viewType: Int): PledgeViewHolder {
        val binding = ItemPledgeCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false)
        return PledgeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PledgeViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PledgeViewHolder(
        private val binding: ItemPledgeCardBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(pledge: Pledge) {
            binding.tvPledgeName.text = pledge.donorName
            binding.tvPledgeFund.text = pledge.fundName
            val formatted = NumberFormat.getNumberInstance(
                Locale("en", "IN")).format(pledge.amount)
            binding.tvPledgeAmount.text = "+₹$formatted"
            val daysAgo = ((System.currentTimeMillis() -
                    pledge.createdAt) / 86400000).toInt()
            binding.tvPledgeDate.text = when {
                daysAgo == 0 -> "Today"
                daysAgo == 1 -> "Yesterday"
                else -> "$daysAgo days ago"
            }
        }
    }

    class PledgeDiffCallback : DiffUtil.ItemCallback<Pledge>() {
        override fun areItemsTheSame(oldItem: Pledge,
                                     newItem: Pledge) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Pledge,
                                        newItem: Pledge) = oldItem == newItem
    }
}