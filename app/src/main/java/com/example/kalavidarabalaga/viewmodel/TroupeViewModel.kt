// app/src/main/java/com/kalavidara/balaga/viewmodel/TroupeViewModel.kt
package com.example.kalavidarabalaga.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kalavidarabalaga.model.Troupe
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class TroupeViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    // All troupes fetched from Firestore
    private val _allTroupes = MutableLiveData<List<Troupe>>()

    // Filtered list shown in the UI
    private val _filteredTroupes = MutableLiveData<List<Troupe>>()
    val filteredTroupes: LiveData<List<Troupe>> = _filteredTroupes

    // Loading and error states
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    // Current filter state
    private var currentArtType: String = "All"
    private var currentDistrict: String = "All"
    private var currentQuery: String = ""

    init {
        fetchTroupes()
    }

    fun fetchTroupes() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val snapshot = db.collection("troupes").get().await()
                val list = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Troupe::class.java)?.copy(id = doc.id)
                }
                _allTroupes.value = list
                applyFilters()
                _isLoading.value = false
            } catch (e: Exception) {
                _errorMessage.value = "Failed to load troupes: ${e.message}"
                _isLoading.value = false
                // Load sample data if Firestore fails (useful during development)
                _allTroupes.value = getSampleTroupes()
                applyFilters()
            }
        }
    }

    fun setArtTypeFilter(artType: String) {
        currentArtType = artType
        applyFilters()
    }

    fun setDistrictFilter(district: String) {
        currentDistrict = district
        applyFilters()
    }

    fun setSearchQuery(query: String) {
        currentQuery = query.trim().lowercase()
        applyFilters()
    }

    private fun applyFilters() {
        val all = _allTroupes.value ?: return
        val filtered = all.filter { troupe ->
            val matchesArtType = currentArtType == "All" ||
                    troupe.artType == currentArtType

            val matchesDistrict = currentDistrict == "All" ||
                    troupe.district == currentDistrict

            val matchesQuery = currentQuery.isEmpty() ||
                    troupe.name.lowercase().contains(currentQuery) ||
                    troupe.artType.lowercase().contains(currentQuery) ||
                    troupe.district.lowercase().contains(currentQuery)

            matchesArtType && matchesDistrict && matchesQuery
        }
        _filteredTroupes.value = filtered
    }

    // Sample data for development/testing before Firestore is set up
    private fun getSampleTroupes(): List<Troupe> = listOf(
        Troupe(
            id = "1",
            name = "Gorava Kunitha Mandali",
            artType = "Dollu Kunitha",
            district = "Mysuru",
            members = 18,
            rating = 4.8f,
            phone = "+919876543210",
            available = true,
            emoji = "🥁",
            tags = listOf("Weddings", "Festivals"),
            equipment = listOf("10 Dollu Drums", "Sound System", "Costumes")
        ),
        Troupe(
            id = "2",
            name = "Shakthi Pooja Sangha",
            artType = "Pooja Kunitha",
            district = "Hassan",
            members = 12,
            rating = 4.6f,
            phone = "+919876543211",
            available = true,
            emoji = "🌺",
            tags = listOf("Temple Events", "Cultural"),
            equipment = listOf("Traditional Costume", "Instruments")
        ),
        Troupe(
            id = "3",
            name = "Sahyadri Yakshagana Dal",
            artType = "Yakshagana",
            district = "Udupi",
            members = 22,
            rating = 4.9f,
            phone = "+919876543212",
            available = false,
            emoji = "🎭",
            tags = listOf("Stage Shows", "Classical"),
            equipment = listOf("Stage Costumes", "Makeup Kit", "Props")
        ),
        Troupe(
            id = "4",
            name = "Veera Veeragase Troupe",
            artType = "Veeragase",
            district = "Tumkur",
            members = 10,
            rating = 4.5f,
            phone = "+919876543213",
            available = true,
            emoji = "⚔️",
            tags = listOf("Festivals", "Processions"),
            equipment = listOf("Swords", "Traditional Dress")
        )
    )
}