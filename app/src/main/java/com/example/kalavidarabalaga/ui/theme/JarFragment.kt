package com.example.kalavidarabalaga.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.kalavidarabalaga.adapter.PledgeAdapter
import com.example.kalavidarabalaga.databinding.FragmentJarBinding
import com.example.kalavidarabalaga.model.Pledge
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class JarFragment : Fragment() {

    private var _binding: FragmentJarBinding? = null
    private val binding get() = _binding!!
    private val db = FirebaseFirestore.getInstance()
    private lateinit var pledgeAdapter: PledgeAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentJarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        fetchPledges()
        setupPledgeButtons()
    }

    private fun setupRecyclerView() {
        pledgeAdapter = PledgeAdapter()
        binding.rvPledges.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPledges.adapter = pledgeAdapter
    }

    private fun fetchPledges() {
        db.collection("pledges")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(20)
            .get()
            .addOnSuccessListener { result ->
                val pledges = result.documents.mapNotNull { doc ->
                    doc.toObject(Pledge::class.java)?.copy(id = doc.id)
                }
                pledgeAdapter.submitList(pledges)
                updateFundProgress() // ← always runs after fetch
            }
    }

    private fun updateFundProgress() {
        // Fetch Fund 1 total
        db.collection("pledges")
            .whereEqualTo("fundId", "fund_sound_system")
            .get()
            .addOnSuccessListener { result ->
                val total = result.documents.sumOf { doc ->
                    doc.getLong("amount") ?: 0L
                }
                val goal = 80000L
                val raised = minOf(total + 54400L, goal)
                val percent = ((raised * 100) / goal).toInt()
                binding.tvFund1Raised.text = "₹${formatAmount(raised)} raised"
                binding.progressFund1.progress = percent
            }

        // Fetch Fund 2 total
        db.collection("pledges")
            .whereEqualTo("fundId", "fund_costume_repair")
            .get()
            .addOnSuccessListener { result ->
                val total = result.documents.sumOf { doc ->
                    doc.getLong("amount") ?: 0L
                }
                val goal = 30000L
                val raised = minOf(total + 12300L, goal)
                val percent = ((raised * 100) / goal).toInt()
                binding.tvFund2Raised.text = "₹${formatAmount(raised)} raised"
                binding.progressFund2.progress = percent
            }
    }

    private fun setupPledgeButtons() {
        binding.btnPledgeFund1.setOnClickListener {
            val dialog = PledgeDialogFragment.newInstance(
                "New Sound System Fund", "fund_sound_system")
            dialog.show(parentFragmentManager, "pledge1")
            // Refresh after dialog closes
            parentFragmentManager.setFragmentResultListener(
                "pledgeAdded", viewLifecycleOwner) { _, _ ->
                fetchPledges()
            }
        }

        binding.btnPledgeFund2.setOnClickListener {
            val dialog = PledgeDialogFragment.newInstance(
                "Costume Repair Fund", "fund_costume_repair")
            dialog.show(parentFragmentManager, "pledge2")
            parentFragmentManager.setFragmentResultListener(
                "pledgeAdded", viewLifecycleOwner) { _, _ ->
                fetchPledges()
            }
        }
    }

    private fun formatAmount(amount: Long): String {
        return when {
            amount >= 100000 -> "${amount / 100000}L"
            amount >= 1000 -> "${amount / 1000},${
                String.format("%03d", amount % 1000)}"
            else -> amount.toString()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}