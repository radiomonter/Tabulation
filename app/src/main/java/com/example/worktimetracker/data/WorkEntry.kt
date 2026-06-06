package com.example.worktimetracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "work_entries")
data class WorkEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val date: String,           // "yyyy-MM-dd"
    val employeeName: String,   // Имя сотрудника
    val timeStart: String,      // "HH:mm"
    val timeEnd: String,        // "HH:mm"
    val pricePerHour: Double,   // Цена за час
    val note: String = ""
)
