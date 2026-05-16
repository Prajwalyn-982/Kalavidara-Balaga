package com.example.kalavidarabalaga.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.kalavidarabalaga.R
import com.example.kalavidarabalaga.databinding.ItemBookingCardBinding
import com.example.kalavidarabalaga.model.Booking
import java.util.Locale

class BookingAdapter : ListAdapter<Booking,
        BookingAdapter.BookingViewHolder>(BookingDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup,
                                    viewType: Int): BookingViewHolder {
        val binding = ItemBookingCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false)
        return BookingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BookingViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class BookingViewHolder(
        private val binding: ItemBookingCardBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(booking: Booking) {
            val ctx = binding.root.context

            // Parse date — format is YYYY-MM-DD
            val parts = booking.eventDate.split("-")
            if (parts.size == 3) {
                val monthNames = listOf("JAN","FEB","MAR","APR","MAY",
                    "JUN","JUL","AUG","SEP","OCT","NOV","DEC")
                val monthIndex = parts[1].toIntOrNull()?.minus(1) ?: 0
                binding.tvBookingMonth.text =
                    monthNames.getOrElse(monthIndex) { "?" }
                binding.tvBookingDay.text = parts[2]
            }

            binding.tvBookingEvent.text = booking.eventType
            binding.tvBookingClient.text = booking.clientName
            binding.tvBookingTroupe.text = "📍 ${booking.troupeName}"

            // Status badge color
            when (booking.status.lowercase(Locale.getDefault())) {
                "confirmed" -> {
                    binding.tvBookingStatus.text = "✓ Confirmed"
                    binding.tvBookingStatus.setBackgroundResource(
                        R.drawable.bg_badge_teal)
                    binding.tvBookingStatus.setTextColor(
                        ctx.getColor(R.color.teal))
                }
                "pending" -> {
                    binding.tvBookingStatus.text = "⏳ Pending"
                    binding.tvBookingStatus.setBackgroundResource(
                        R.drawable.bg_badge_gold)
                    binding.tvBookingStatus.setTextColor(
                        ctx.getColor(R.color.gold))
                }
                else -> {
                    binding.tvBookingStatus.text = booking.status
                }
            }
        }
    }

    class BookingDiffCallback : DiffUtil.ItemCallback<Booking>() {
        override fun areItemsTheSame(oldItem: Booking,
                                     newItem: Booking) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Booking,
                                        newItem: Booking) = oldItem == newItem
    }
}