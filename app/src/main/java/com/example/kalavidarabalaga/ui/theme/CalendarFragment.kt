package com.example.kalavidarabalaga.ui
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.kalavidarabalaga.adapter.BookingAdapter
import com.example.kalavidarabalaga.databinding.FragmentCalendarBinding
import com.example.kalavidarabalaga.model.Booking
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar
import java.util.Locale

class CalendarFragment : Fragment() {

    private var _binding: FragmentCalendarBinding? = null
    private val binding get() = _binding!!
    private val db = FirebaseFirestore.getInstance()
    private lateinit var adapter: BookingAdapter
    private var allBookings = listOf<Booking>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCalendarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        fetchAllBookings()
        setupCalendarListener()
    }

    private fun setupRecyclerView() {
        adapter = BookingAdapter()
        binding.rvBookings.layoutManager = LinearLayoutManager(requireContext())
        binding.rvBookings.adapter = adapter
    }

    private fun fetchAllBookings() {
        db.collection("bookings")
            .orderBy("eventDate")
            .get()
            .addOnSuccessListener { result ->
                allBookings = result.documents.mapNotNull { doc ->
                    doc.toObject(Booking::class.java)?.copy(id = doc.id)
                }
                showBookingsForDate(getTodayDate())
            }
            .addOnFailureListener { e ->
                Toast.makeText(requireContext(),
                    "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun setupCalendarListener() {
        binding.calendarView.setOnDateChangeListener { _, year, month, day ->
            val selectedDate = String.format(
                Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, day)
            showBookingsForDate(selectedDate)
        }
    }

    private fun showBookingsForDate(date: String) {
        val filtered = allBookings.filter { it.eventDate == date }

        // Format display date
        val parts = date.split("-")
        if (parts.size == 3) {
            binding.tvSelectedDate.text =
                "BOOKINGS FOR ${parts[2]}/${parts[1]}/${parts[0]}"
        }

        binding.tvBookingCount.text = "${filtered.size} booking(s)"

        if (filtered.isEmpty()) {
            binding.tvCalendarEmpty.visibility = View.VISIBLE
            binding.rvBookings.visibility = View.GONE
        } else {
            binding.tvCalendarEmpty.visibility = View.GONE
            binding.rvBookings.visibility = View.VISIBLE
        }

        adapter.submitList(filtered)
    }

    private fun getTodayDate(): String {
        val cal = Calendar.getInstance()
        return String.format(
            Locale.getDefault(),
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}