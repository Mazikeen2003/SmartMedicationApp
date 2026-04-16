package com.example.smartmedicationapp.domain.model

data class MedicationModel(
    val id: Int = 0,
    val name: String,
    val dosage: String,
    val time: Long,
    val isTaken: Boolean = false
)
