package com.example.smartmedicationapp.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.smartmedicationapp.data.local.dao.MedicationDao
import com.example.smartmedicationapp.data.local.entity.Medication

@Database(entities = [Medication::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun medicationDao(): MedicationDao
}
