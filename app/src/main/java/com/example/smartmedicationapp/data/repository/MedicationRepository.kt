package com.example.smartmedicationapp.data.repository

import com.example.smartmedicationapp.data.local.dao.MedicationDao
import com.example.smartmedicationapp.data.local.entity.Medication
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MedicationRepository @Inject constructor(
    private val medicationDao: MedicationDao
) {
    fun getAllMedications(): Flow<List<Medication>> = medicationDao.getAllMedications()

    suspend fun getMedicationById(id: Int): Medication? = medicationDao.getMedicationById(id)

    suspend fun insertMedication(medication: Medication): Long = medicationDao.insertMedication(medication)

    suspend fun deleteMedication(medication: Medication) = medicationDao.deleteMedication(medication)

    suspend fun updateMedication(medication: Medication) = medicationDao.updateMedication(medication)
}
