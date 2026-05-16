package com.example.kalavidarabalaga.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.kalavidarabalaga.R
import com.example.kalavidarabalaga.databinding.ItemDashboardBookingBinding
import com.example.kalavidarabalaga.model.Booking

class DashboardAdapter(
    private val onAccept: (Booking) -> Unit,
    private val onReject: (Booking) -> Unit
) : ListAdapter<Booking, DashboardAdapter.DashboardViewHolder>(
    DashboardDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup,
                                    viewType: Int): DashboardViewHolder {
        val binding = ItemDashboardBookingBinding.inflate(
            LayoutInflater.from(parent.context), parent, false)
        return DashboardViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DashboardViewHolder,
                                  position: Int) {
        holder.bind(getItem(position))
    }

    inner class DashboardViewHolder(
        private val binding: ItemDashboardBookingBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(booking: Booking) {
            val ctx = binding.root.context
            binding.tvClientName.text = booking.clientName
            binding.tvEventInfo.text =
                "${booking.eventType} · ${formatDate(booking.eventDate)}"
            binding.tvClientPhone.text = "📞 ${booking.clientPhone}"

            when (booking.status.lowercase()) {
                "confirmed" -> {
                    binding.tvStatus.text = "✓ Confirmed"
                    binding.tvStatus.setBackgroundResource(
                        R.drawable.bg_badge_teal)
                    binding.tvStatus.setTextColor(
                        ctx.getColor(R.color.teal))
                    binding.layoutActions.visibility = View.GONE
                }
                "rejected" -> {
                    binding.tvStatus.text = "✗ Rejected"
                    binding.tvStatus.setBackgroundResource(
                        R.drawable.bg_badge_grey)
                    binding.tvStatus.setTextColor(
                        ctx.getColor(R.color.grey))
                    binding.layoutActions.visibility = View.GONE
                }
                else -> {
                    binding.tvStatus.text = "⏳ Pending"
                    binding.tvStatus.setBackgroundResource(
                        R.drawable.bg_badge_gold)
                    binding.tvStatus.setTextColor(
                        ctx.getColor(R.color.gold))
                    binding.layoutActions.visibility = View.VISIBLE
                    binding.btnAccept.setOnClickListener {
                        onAccept(booking) }
                    binding.btnReject.setOnClickListener {
                        onReject(booking) }
                }
            }
        }

        private fun formatDate(date: String): String {
            val parts = date.split("-")
            if (parts.size != 3) return date
            val months = listOf("Jan","Feb","Mar","Apr","May","Jun",
                "Jul","Aug","Sep","Oct","Nov","Dec")
            val m = parts[1].toIntOrNull()?.minus(1) ?: 0
            return "${parts[2]} ${months.getOrElse(m){"?"}} ${parts[0]}"
        }
    }

    class DashboardDiffCallback : DiffUtil.ItemCallback<Booking>() {
        override fun areItemsTheSame(oldItem: Booking,
                                     newItem: Booking) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Booking,
                                        newItem: Booking) = oldItem == newItem
    }
}