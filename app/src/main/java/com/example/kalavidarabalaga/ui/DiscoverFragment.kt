package com.example.kalavidarabalaga.ui

import androidx.navigation.fragment.findNavController
import com.example.kalavidarabalaga.R
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.kalavidarabalaga.adapter.ArtistAdapter
import com.example.kalavidarabalaga.databinding.FragmentDiscoverBinding
import com.example.kalavidarabalaga.viewmodel.TroupeViewModel

class DiscoverFragment : Fragment() {

    private var _binding: FragmentDiscoverBinding? = null
    private val binding get() = _binding!!
    private val viewModel: TroupeViewModel by viewModels()
    private lateinit var adapter: ArtistAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDiscoverBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSearchBar()
        setupChips()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        adapter = ArtistAdapter { troupe ->
            val bundle = Bundle().apply {
                putString("troupeId", troupe.id)
                putString("troupeName", troupe.name)
                putString("troupeArtType", troupe.artType)
                putString("troupeDistrict", troupe.district)
                putString("troupePhone", troupe.phone)
                putString("troupeEmoji", troupe.emoji)
                putInt("troupeMembers", troupe.members)
                putFloat("troupeRating", troupe.rating)
                putBoolean("troupeAvailable", troupe.available)
                putStringArrayList("troupeEquipment",
                    ArrayList(troupe.equipment))
            }
            findNavController().navigate(
                R.id.action_discover_to_profile, bundle)
        }
        binding.rvArtists.layoutManager = LinearLayoutManager(requireContext())
        binding.rvArtists.adapter = adapter
    }

    private fun setupSearchBar() {
        binding.searchBar.addTextChangedListener { text ->
            viewModel.setSearchQuery(text.toString())
        }
    }

    private fun setupChips() {
        binding.chipGroupArtType.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isEmpty()) return@setOnCheckedStateChangeListener
            val chip = group.findViewById<com.google.android.material.chip.Chip>(checkedIds[0])
            val artType = chip?.text?.toString() ?: "All"
            viewModel.setArtTypeFilter(artType)
        }

        binding.chipGroupDistrict.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isEmpty()) return@setOnCheckedStateChangeListener
            val chip = group.findViewById<com.google.android.material.chip.Chip>(checkedIds[0])
            val district = when (chip?.text?.toString()) {
                "All Districts" -> "All"
                else -> chip?.text?.toString() ?: "All"
            }
            viewModel.setDistrictFilter(district)
        }
    }

    private fun observeViewModel() {
        viewModel.filteredTroupes.observe(viewLifecycleOwner) { troupes ->
            adapter.submitList(troupes)
            binding.tvEmpty.visibility =
                if (troupes.isEmpty()) View.VISIBLE else View.GONE
            binding.rvArtists.visibility =
                if (troupes.isEmpty()) View.GONE else View.VISIBLE
            binding.tvSectionLabel.text = "FEATURED TROUPES (${troupes.size})"
        }
        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            message?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}