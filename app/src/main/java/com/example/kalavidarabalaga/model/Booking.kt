package com.example.kalavidarabalaga.model

data class Booking(
    val id: String = "",
    val troupeId: String = "",
    val troupeName: String = "",
    val clientName: String = "",
    val eventType: String = "",
    val eventDate: String = "",
    val clientPhone: String = "",
    val status: String = "pending",
    val createdAt: Long = 0L
)