// app/src/main/java/com/kalavidara/balaga/model/Troupe.kt
package com.example.kalavidarabalaga.model

data class Troupe(
    val id: String = "",
    val name: String = "",
    val artType: String = "",
    val district: String = "",
    val members: Int = 0,
    val rating: Float = 0.0f,
    val phone: String = "",
    val available: Boolean = true,
    val emoji: String = "🥁",
    val tags: List<String> = emptyList(),
    val equipment: List<String> = emptyList()
)