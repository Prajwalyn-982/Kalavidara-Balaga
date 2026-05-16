package com.example.kalavidarabalaga.ui

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.example.kalavidarabalaga.databinding.FragmentBookingDialogBinding
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar
import java.util.Locale

class BookingDialogFragment : DialogFragment() {

    private var _binding: FragmentBookingDialogBinding? = null
    private val binding get() = _binding!!
    private val db = FirebaseFirestore.getInstance()
    private var selectedDate = ""

    companion object {
        fun newInstance(troupeName: String, troupePhone: String,
                        troupeId: String, district: String): BookingDialogFragment {
            return BookingDialogFragment().apply {
                arguments = Bundle().apply {
                    putString("troupeName", troupeName)
                    putString("troupePhone", troupePhone)
                    putString("troupeId", troupeId)
                    putString("district", district)
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBookingDialogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onStart() {
        super.onStart()
        // Make dialog full width
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val troupeName = arguments?.getString("troupeName") ?: ""
        val troupeId = arguments?.getString("troupeId") ?: ""
        val district = arguments?.getString("district") ?: ""

        // Set subtitle
        binding.tvDialogSubtitle.text = "$troupeName · $district"

        // Date picker
        binding.etEventDate.setOnClickListener { showDatePicker() }

        // Cancel button
        binding.btnCancel.setOnClickListener { dismiss() }

        // Submit button
        binding.btnSubmitBooking.setOnClickListener {
            submitBooking(troupeId, troupeName)
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                selectedDate = String.format(
                    Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, day)
                binding.etEventDate.setText(
                    String.format(Locale.getDefault(),
                        "%02d/%02d/%04d", day, month + 1, year))
                // Check for double booking when date is selected
                checkDoubleBooking(arguments?.getString("troupeId") ?: "")
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun checkDoubleBooking(troupeId: String) {
        if (selectedDate.isEmpty() || troupeId.isEmpty()) return

        db.collection("bookings")
            .whereEqualTo("troupeId", troupeId)
            .whereEqualTo("eventDate", selectedDate)
            .get()
            .addOnSuccessListener { result ->
                if (!result.isEmpty) {
                    // Date already booked — show warning
                    binding.tvBookingWarning.visibility = View.VISIBLE
                    binding.btnSubmitBooking.isEnabled = false
                    binding.btnSubmitBooking.alpha = 0.5f
                } else {
                    // Date is free
                    binding.tvBookingWarning.visibility = View.GONE
                    binding.btnSubmitBooking.isEnabled = true
                    binding.btnSubmitBooking.alpha = 1.0f
                }
            }
    }

    private fun submitBooking(troupeId: String, troupeName: String) {
        val clientName = binding.etClientName.text.toString().trim()
        val eventType = binding.etEventType.text.toString().trim()
        val clientPhone = binding.etClientPhone.text.toString().trim()

        // Validate fields
        if (clientName.isEmpty()) {
            binding.etClientName.error = "Please enter your name"
            return
        }
        if (eventType.isEmpty()) {
            binding.etEventType.error = "Please enter event type"
            return
        }
        if (selectedDate.isEmpty()) {
            Toast.makeText(requireContext(),
                "Please select a date", Toast.LENGTH_SHORT).show()
            return
        }
        if (clientPhone.isEmpty()) {
            binding.etClientPhone.error = "Please enter your phone"
            return
        }
        if (clientPhone.length < 10) {
            binding.etClientPhone.error = "Enter valid 10 digit number"
            return
        }

        // Disable button to prevent double submit
        binding.btnSubmitBooking.isEnabled = false
        binding.btnSubmitBooking.text = "Sending..."

        // Save to Firestore
        val booking = hashMapOf(
            "troupeId" to troupeId,
            "troupeName" to troupeName,
            "clientName" to clientName,
            "eventType" to eventType,
            "eventDate" to selectedDate,
            "clientPhone" to clientPhone,
            "status" to "pending",
            "createdAt" to System.currentTimeMillis()
        )

        db.collection("bookings")
            .add(booking)
            .addOnSuccessListener {
                Toast.makeText(requireContext(),
                    "✅ Inquiry sent successfully!", Toast.LENGTH_LONG).show()
                dismiss()
            }
            .addOnFailureListener { e ->
                Toast.makeText(requireContext(),
                    "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                binding.btnSubmitBooking.isEnabled = true
                binding.btnSubmitBooking.text = "Send Inquiry"
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}