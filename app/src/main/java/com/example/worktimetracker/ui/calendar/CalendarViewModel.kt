package com.example.worktimetracker.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.worktimetracker.data.WorkEntry
import com.example.worktimetracker.data.dailyAmount
import com.example.worktimetracker.data.hoursWorked
import com.example.worktimetracker.repository.WorkRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

data class DaySummary(
    val totalHours: Double,
    val totalAmount: Double,
    val entries: List<WorkEntry>
)

class CalendarViewModel(private val repository: WorkRepository) : ViewModel() {

    private val monthFmt = DateTimeFormatter.ofPattern("yyyy-MM")
    private val dateFmt  = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    // Текущий отображаемый месяц
    private val _currentMonth = MutableStateFlow(YearMonth.now())
    val currentMonth: StateFlow<YearMonth> = _currentMonth.asStateFlow()

    // Все записи за месяц сгруппированные по дате
    val dayMap: StateFlow<Map<String, DaySummary>> = _currentMonth
        .flatMapLatest { month ->
            repository.getEntriesForMonth(month.format(monthFmt))
        }
        .map { entries ->
            entries.groupBy { it.date }.mapValues { (_, list) ->
                DaySummary(
                    totalHours  = list.sumOf { it.hoursWorked() },
                    totalAmount = list.sumOf { it.dailyAmount() },
                    entries     = list
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    // Итого за месяц
    val monthTotals: StateFlow<Pair<Double, Double>> = dayMap
        .map { map ->
            val hours  = map.values.sumOf { it.totalHours }
            val amount = map.values.sumOf { it.totalAmount }
            Pair(hours, amount)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Pair(0.0, 0.0))

    // Имена сотрудников для автодополнения
    val employeeNames: StateFlow<List<String>> = repository.getAllEmployeeNames()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Выбранный день
    private val _selectedDate = MutableStateFlow<LocalDate?>(null)
    val selectedDate: StateFlow<LocalDate?> = _selectedDate.asStateFlow()

    // Записи выбранного дня (для диалога)
    val selectedDayEntries: StateFlow<List<WorkEntry>> = _selectedDate
        .flatMapLatest { date ->
            if (date != null) repository.getEntriesForDate(date.format(dateFmt))
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Диалог добавления/редактирования
    private val _editEntry = MutableStateFlow<WorkEntry?>(null)
    val editEntry: StateFlow<WorkEntry?> = _editEntry.asStateFlow()

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun dismissDayDialog() {
        _selectedDate.value = null
    }

    fun openAddEntry(date: LocalDate) {
        _editEntry.value = WorkEntry(
            date = date.format(dateFmt),
            employeeName = "",
            timeStart = "07:00",
            timeEnd = "17:00",
            pricePerHour = 0.0
        )
    }

    fun openEditEntry(entry: WorkEntry) {
        _editEntry.value = entry
    }

    fun dismissEditDialog() {
        _editEntry.value = null
    }

    fun saveEntry(entry: WorkEntry) {
        viewModelScope.launch {
            if (entry.id == 0) {
                repository.saveEntry(entry)
            } else {
                repository.updateEntry(entry)
            }
            _editEntry.value = null
        }
    }

    fun deleteEntry(id: Int) {
        viewModelScope.launch {
            repository.deleteEntry(id)
        }
    }

    // Все записи (для синхронизации)
    val allEntries: StateFlow<List<WorkEntry>> = repository.getAllEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Показ диалога синхронизации
    private val _showSync = MutableStateFlow(false)
    val showSync: StateFlow<Boolean> = _showSync.asStateFlow()

    fun showSyncDialog() { _showSync.value = true }
    fun dismissSyncDialog() { _showSync.value = false }

    fun previousMonth() { _currentMonth.value = _currentMonth.value.minusMonths(1) }
    fun nextMonth()     { _currentMonth.value = _currentMonth.value.plusMonths(1) }
    fun goToToday()     { _currentMonth.value = YearMonth.now() }

    // Экспорт — возвращает список всех записей за месяц одним списком
    suspend fun getEntriesForExport(): List<WorkEntry> {
        return repository.getEntriesForMonth(
            _currentMonth.value.format(DateTimeFormatter.ofPattern("yyyy-MM"))
        ).first()
    }

    class Factory(private val repository: WorkRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            CalendarViewModel(repository) as T
    }
}
