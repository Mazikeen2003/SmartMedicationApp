package com.example.smartmedicationapp.utils

object Validator {
    fun validateMedicationName(name: String): Boolean {
        return name.isNotBlank()
    }

    fun validateDosage(dosage: String): Boolean {
        return dosage.isNotBlank()
    }
}
