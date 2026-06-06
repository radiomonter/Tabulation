package com.example.worktimetracker.repository

import com.example.worktimetracker.data.WorkDao
import com.example.worktimetracker.data.WorkEntry
import kotlinx.coroutines.flow.Flow

class WorkRepository(private val dao: WorkDao) {

    fun getEntriesForMonth(yearMonth: String): Flow<List<WorkEntry>> =
        dao.getByMonth(yearMonth)

    fun getEntriesForDate(date: String): Flow<List<WorkEntry>> =
        dao.getByDate(date)

    fun getAllEntries(): Flow<List<WorkEntry>> =
        dao.getAllEntries()

    fun getAllEmployeeNames(): Flow<List<String>> =
        dao.getAllEmployeeNames()

    suspend fun getEntryById(id: Int): WorkEntry? =
        dao.getById(id)

    suspend fun saveEntry(entry: WorkEntry): Long =
        dao.insert(entry)

    suspend fun updateEntry(entry: WorkEntry) =
        dao.update(entry)

    suspend fun deleteEntry(id: Int) =
        dao.deleteById(id)
}
