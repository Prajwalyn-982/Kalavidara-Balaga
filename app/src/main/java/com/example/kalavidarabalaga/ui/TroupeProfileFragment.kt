package com.example.kalavidarabalaga.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.chip.Chip
import com.example.kalavidarabalaga.R
import com.example.kalavidarabalaga.databinding.FragmentTroupeProfileBinding

class TroupeProfileFragment : Fragment() {

    private var _binding: FragmentTroupeProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTroupeProfileBinding.inflate(
            inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val args = requireArguments()
        val name = args.getString("troupeName", "")
        val artType = args.getString("troupeArtType", "")
        val district = args.getString("troupeDistrict", "")
        val emoji = args.getString("troupeEmoji", "🥁")
        val members = args.getInt("troupeMembers", 0)
        val rating = args.getFloat("troupeRating", 0.0f)
        val available = args.getBoolean("troupeAvailable", true)
        val equipment = args.getStringArrayList("troupeEquipment")
            ?: arrayListOf()
        val troupeId = args.getString("troupeId", "")
        val phone = args.getString("troupePhone", "")

        // Basic info
        binding.tvProfileEmoji.text = emoji
        binding.tvProfileName.text = name
        binding.tvProfileArtType.text = artType
        binding.tvProfileDistrict.text = "📍 $district District"
        binding.tvStatMembers.text = if (members > 0)
            members.toString() else "12"
        binding.tvStatRating.text = if (rating > 0)
            "${rating}★" else "4.5★"

        if (available) {
            binding.tvStatAvailability.text = "✓"
            binding.tvStatAvailability.setTextColor(
                requireContext().getColor(R.color.teal))
        } else {
            binding.tvStatAvailability.text = "✗"
            binding.tvStatAvailability.setTextColor(
                requireContext().getColor(R.color.grey))
        }

        // About
        binding.tvAbout.text = getAboutText(artType, name, district)

        // Equipment chips
        binding.chipGroupEquipment.removeAllViews()
        val equipList = if (equipment.isEmpty())
            getDefaultEquipment(artType) else equipment.toList()
        equipList.forEach { item ->
            val chip = Chip(requireContext()).apply {
                text = item
                isClickable = false
                setChipBackgroundColorResource(R.color.purple_light)
                setTextColor(requireContext().getColor(R.color.purple))
            }
            binding.chipGroupEquipment.addView(chip)
        }

        // Performance info
        binding.tvPerformanceType.text = artType
        binding.tvDuration.text = getDuration(artType)
        binding.tvServiceArea.text = "50 km"

        // Occasions chips
        binding.chipGroupOccasions.removeAllViews()
        getOccasions(artType).forEach { occasion ->
            val chip = Chip(requireContext()).apply {
                text = occasion
                isClickable = false
                setChipBackgroundColorResource(R.color.gold_light)
                setTextColor(requireContext().getColor(R.color.gold))
            }
            binding.chipGroupOccasions.addView(chip)
        }

        // Back button
        binding.tvBackButton.setOnClickListener {
            findNavController().popBackStack()
        }

        // Book button
        binding.btnBookNow.setOnClickListener {
            val dialog = BookingDialogFragment.newInstance(
                name, phone, troupeId, district)
            dialog.show(parentFragmentManager, "booking")
        }
    }

    private fun getDuration(artType: String) = when (artType) {
        "Yakshagana" -> "3-8 hrs"
        "Dollu Kunitha" -> "45-90 min"
        "Veeragase" -> "30-60 min"
        else -> "45-90 min"
    }

    private fun getOccasions(artType: String) = when (artType) {
        "Dollu Kunitha" -> listOf(
            "Weddings", "Festivals", "Corporate Events",
            "Temple Fairs", "Dasara", "Processions")
        "Yakshagana" -> listOf(
            "Stage Shows", "Cultural Festivals",
            "Religious Events", "School Programs")
        "Pooja Kunitha" -> listOf(
            "Temple Festivals", "Religious Ceremonies",
            "Village Fairs", "Navaratri")
        "Veeragase" -> listOf(
            "Dasara", "Festivals", "Processions",
            "Religious Events", "Cultural Shows")
        else -> listOf("Weddings", "Festivals",
            "Cultural Events", "Religious Ceremonies")
    }

    private fun getDefaultEquipment(artType: String) = when (artType) {
        "Dollu Kunitha" -> listOf("10 Dollu Drums",
            "Sound System", "Traditional Costumes", "LED Lights")
        "Pooja Kunitha" -> listOf("Pooja Vessels",
            "Traditional Lamps", "Silk Costumes", "Flowers")
        "Yakshagana" -> listOf("Stage Costumes",
            "Headgear", "Makeup Kit", "Chande Drums", "Props")
        "Veeragase" -> listOf("Swords", "Shields",
            "Traditional Dress", "Face Paint")
        else -> listOf("Traditional Instruments",
            "Costumes", "Sound System")
    }

    private fun getAboutText(artType: String,
                             name: String, district: String) = when (artType) {
        "Dollu Kunitha" ->
            "$name from $district is a premier Dollu Kunitha troupe. " +
                    "Dollu Kunitha is a vigorous drum dance of Karnataka performed " +
                    "by the Kuruba community. Performers wear colorful costumes " +
                    "and beat large drums while dancing energetically during " +
                    "festivals, fairs and auspicious occasions."
        "Pooja Kunitha" ->
            "$name from $district specializes in Pooja Kunitha, " +
                    "a traditional ritual dance of Karnataka. Performers " +
                    "carry decorated pots on their heads while dancing to " +
                    "traditional instruments during temple festivals."
        "Yakshagana" ->
            "$name from $district is a celebrated Yakshagana troupe. " +
                    "Yakshagana is a traditional theatre combining dance, music, " +
                    "dialogue and costume depicting stories from Hindu epics " +
                    "like Ramayana and Mahabharata."
        "Veeragase" ->
            "$name from $district performs Veeragase, a heroic dance " +
                    "associated with Lord Veerabhadra. Performers dress as warriors " +
                    "executing vigorous movements during Dasara and festivals."
        else ->
            "$name is a traditional folk troupe from $district " +
                    "preserving Karnataka's rich cultural heritage."
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}