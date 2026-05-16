package com.example.kalavidarabalaga

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.kalavidarabalaga.adapter.DashboardAdapter
import com.example.kalavidarabalaga.databinding.ActivityTroupeDashboardBinding
import com.example.kalavidarabalaga.model.Booking
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class TroupeDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTroupeDashboardBinding
    private lateinit var adapter: DashboardAdapter
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var allBookings = listOf<Booking>()
    private var currentFilter = "All"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTroupeDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Check login
        if (auth.currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        binding.tvTroupeEmail.text = auth.currentUser?.email ?: ""

        setupRecyclerView()
        setupFilterChips()
        fetchBookings()

        binding.btnLogout.setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun setupRecyclerView() {
        adapter = DashboardAdapter(
            onAccept = { booking -> updateBookingStatus(booking, "confirmed") },
            onReject = { booking -> updateBookingStatus(booking, "rejected") }
        )
        binding.rvDashboardBookings.layoutManager =
            LinearLayoutManager(this)
        binding.rvDashboardBookings.adapter = adapter
    }

    private fun setupFilterChips() {
        binding.chipGroupFilter.setOnCheckedStateChangeListener {
                group, checkedIds ->
            if (checkedIds.isEmpty()) return@setOnCheckedStateChangeListener
            val chip = group.findViewById<
            com.google.android.material.chip.Chip>(checkedIds[0])
            currentFilter = chip?.text?.toString() ?: "All"
            binding.tvInquiriesLabel.text =
                "${currentFilter.uppercase()} INQUIRIES"
            applyFilter()
        }
    }

    private fun fetchBookings() {
        db.collection("bookings")
            .orderBy("createdAt",
                com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Toast.makeText(this,
                        "Error: ${error.message}",
                        Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }
                allBookings = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Booking::class.java)?.copy(id = doc.id)
                } ?: listOf()

                updateStats()
                applyFilter()
            }
    }

    private fun applyFilter() {
        val filtered = when (currentFilter) {
            "Pending" -> allBookings.filter {
                it.status.lowercase() == "pending" }
            "Confirmed" -> allBookings.filter {
                it.status.lowercase() == "confirmed" }
            "Rejected" -> allBookings.filter {
                it.status.lowercase() == "rejected" }
            else -> allBookings
        }

        adapter.submitList(filtered)

        if (filtered.isEmpty()) {
            binding.tvDashboardEmpty.visibility = View.VISIBLE
            binding.rvDashboardBookings.visibility = View.GONE
        } else {
            binding.tvDashboardEmpty.visibility = View.GONE
            binding.rvDashboardBookings.visibility = View.VISIBLE
        }
    }

    private fun updateStats() {
        val pending = allBookings.count {
            it.status.lowercase() == "pending" }
        val confirmed = allBookings.count {
            it.status.lowercase() == "confirmed" }
        binding.tvStatPending.text = pending.toString()
        binding.tvStatConfirmed.text = confirmed.toString()
        binding.tvStatTotal.text = allBookings.size.toString()
    }

    private fun updateBookingStatus(booking: Booking, status: String) {
        db.collection("bookings").document(booking.id)
            .update("status", status)
            .addOnSuccessListener {
                val msg = if (status == "confirmed")
                    "✅ Booking confirmed!" else "❌ Booking rejected"
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this,
                    "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}