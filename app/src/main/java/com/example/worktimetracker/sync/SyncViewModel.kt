package com.example.worktimetracker.sync

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.worktimetracker.data.WorkEntry
import com.example.worktimetracker.repository.WorkRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class SyncState(
    val isSignedIn: Boolean = false,
    val accountName: String = "",
    val isSyncing: Boolean = false,
    val lastSyncTime: String = "",
    val error: String? = null,
    val spreadsheetUrl: String = ""
)

class SyncViewModel(
    private val context: Context,
    private val repository: WorkRepository,
    private val sheetsManager: GoogleSheetsManager
) : ViewModel() {

    private val prefs = context.getSharedPreferences("sync_prefs", Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(SyncState(
        isSignedIn = prefs.getString("account_name", null) != null,
        accountName = prefs.getString("account_name", "") ?: ""
    ))
    val state: StateFlow<SyncState> = _state.asStateFlow()

    fun onSignedIn(accountName: String) {
        prefs.edit().putString("account_name", accountName).apply()
        _state.value = _state.value.copy(
            isSignedIn = true,
            accountName = accountName
        )
    }

    fun signOut() {
        prefs.edit().remove("account_name").apply()
        prefs.edit().remove(GoogleSheetsManager.SPREADSHEET_ID_KEY).apply()
        _state.value = SyncState()
    }

    fun syncNow(allEntries: List<WorkEntry>) {
        val accountName = _state.value.accountName
        if (accountName.isEmpty()) return

        viewModelScope.launch {
            _state.value = _state.value.copy(isSyncing = true, error = null)
            try {
                val credential = sheetsManager.getCredential(accountName)
                val spreadsheetId = sheetsManager.getOrCreateSpreadsheet(credential)
                sheetsManager.syncEntries(credential, spreadsheetId, allEntries)

                val url = sheetsManager.getSpreadsheetUrl(spreadsheetId)
                val time = java.time.LocalTime.now()
                    .format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))

                _state.value = _state.value.copy(
                    isSyncing = false,
                    lastSyncTime = "Синхронизировано в $time",
                    spreadsheetUrl = url
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isSyncing = false,
                    error = "Ошибка: ${e.message?.take(80)}"
                )
            }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    class Factory(
        private val context: Context,
        private val repository: WorkRepository,
        private val sheetsManager: GoogleSheetsManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            SyncViewModel(context, repository, sheetsManager) as T
    }
}
