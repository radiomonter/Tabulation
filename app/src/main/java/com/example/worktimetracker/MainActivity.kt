package com.example.worktimetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.worktimetracker.data.WorkDatabase
import com.example.worktimetracker.repository.WorkRepository
import com.example.worktimetracker.sync.GoogleSheetsManager
import com.example.worktimetracker.sync.SyncViewModel
import com.example.worktimetracker.ui.calendar.CalendarScreen
import com.example.worktimetracker.ui.calendar.CalendarViewModel
import com.example.worktimetracker.ui.theme.WorkTimeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = WorkDatabase.getInstance(applicationContext)
        val repository = WorkRepository(db.workDao())
        val sheetsManager = GoogleSheetsManager(applicationContext)

        setContent {
            WorkTimeTheme {
                val calendarViewModel: CalendarViewModel = viewModel(
                    factory = CalendarViewModel.Factory(repository)
                )
                val syncViewModel: SyncViewModel = viewModel(
                    factory = SyncViewModel.Factory(applicationContext, repository, sheetsManager)
                )
                CalendarScreen(
                    viewModel = calendarViewModel,
                    syncViewModel = syncViewModel
                )
            }
        }
    }
}
