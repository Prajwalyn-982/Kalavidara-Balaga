package com.example.kalavidarabalaga.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.example.kalavidarabalaga.databinding.FragmentPledgeDialogBinding
import com.google.firebase.firestore.FirebaseFirestore

class PledgeDialogFragment : DialogFragment() {

    private var _binding: FragmentPledgeDialogBinding? = null
    private val binding get() = _binding!!
    private val db = FirebaseFirestore.getInstance()

    companion object {
        fun newInstance(fundName: String,
                        fundId: String): PledgeDialogFragment {
            return PledgeDialogFragment().apply {
                arguments = Bundle().apply {
                    putString("fundName", fundName)
                    putString("fundId", fundId)
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPledgeDialogBinding.inflate(
            inflater, container, false)
        return binding.root
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val fundName = arguments?.getString("fundName") ?: ""
        val fundId = arguments?.getString("fundId") ?: ""

        binding.tvPledgeDialogFund.text = fundName

        // Quick amount chips fill the amount field
        binding.chipGroupAmounts.setOnCheckedStateChangeListener {
                group, checkedIds ->
            if (checkedIds.isEmpty()) return@setOnCheckedStateChangeListener
            val chip = group.findViewById<com.google.android.material.chip.Chip>(checkedIds[0])

            val amount = chip?.text?.toString()
                ?.replace("₹", "")
                ?.replace(",", "")

            binding.etPledgeAmount.setText(amount)

        }

        binding.btnCancelPledge.setOnClickListener { dismiss() }

        binding.btnSubmitPledge.setOnClickListener {
            submitPledge(fundName, fundId)
        }
    }

    private fun submitPledge(fundName: String, fundId: String) {
        val donorName = binding.etDonorName.text.toString().trim()
        val amountStr = binding.etPledgeAmount.text.toString().trim()

        if (donorName.isEmpty()) {
            binding.etDonorName.error = "Please enter your name"
            return
        }
        if (amountStr.isEmpty()) {
            binding.etPledgeAmount.error = "Please enter an amount"
            return
        }
        val amount = amountStr.toLongOrNull()
        if (amount == null || amount <= 0) {
            binding.etPledgeAmount.error = "Enter a valid amount"
            return
        }

        binding.btnSubmitPledge.isEnabled = false
        binding.btnSubmitPledge.text = "Pledging..."

        val pledge = hashMapOf(
            "donorName" to donorName,
            "amount" to amount,
            "fundName" to fundName,
            "fundId" to fundId,
            "createdAt" to System.currentTimeMillis()
        )

        db.collection("pledges")
            .add(pledge)
            .addOnSuccessListener {
                // Notify JarFragment to refresh
                parentFragmentManager.setFragmentResult(
                    "pledgeAdded", Bundle())
                Toast.makeText(requireContext(),
                    "🙏 Thank you for pledging ₹$amount!",
                    Toast.LENGTH_LONG).show()
                dismiss()
            }
            .addOnFailureListener { e ->
                Toast.makeText(requireContext(),
                    "Failed: ${e.message}",
                    Toast.LENGTH_SHORT).show()
                binding.btnSubmitPledge.isEnabled = true
                binding.btnSubmitPledge.text = "Pledge Now"
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}