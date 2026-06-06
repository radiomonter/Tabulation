package com.example.worktimetracker.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkDao {

    // Все записи за месяц ("yyyy-MM")
    @Query("SELECT * FROM work_entries WHERE date LIKE :yearMonth || '%' ORDER BY date ASC, employeeName ASC")
    fun getByMonth(yearMonth: String): Flow<List<WorkEntry>>

    // Все записи вообще
    @Query("SELECT * FROM work_entries ORDER BY date ASC, employeeName ASC")
    fun getAllEntries(): Flow<List<WorkEntry>>

    // Записи за конкретный день
    @Query("SELECT * FROM work_entries WHERE date = :date ORDER BY employeeName ASC")
    fun getByDate(date: String): Flow<List<WorkEntry>>

    // Одна запись по id
    @Query("SELECT * FROM work_entries WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): WorkEntry?

    // Все имена (для автодополнения)
    @Query("SELECT DISTINCT employeeName FROM work_entries ORDER BY employeeName ASC")
    fun getAllEmployeeNames(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: WorkEntry): Long

    @Update
    suspend fun update(entry: WorkEntry)

    @Query("DELETE FROM work_entries WHERE id = :id")
    suspend fun deleteById(id: Int)
}
