package com.example.kalavidarabalaga.model

data class Pledge(
    val id: String = "",
    val donorName: String = "",
    val amount: Long = 0L,
    val fundName: String = "",
    val fundId: String = "",
    val createdAt: Long = 0L
)