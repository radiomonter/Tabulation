package com.example.worktimetracker.sync

import android.content.Context
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.drive.Drive
import com.google.api.services.drive.DriveScopes
import com.google.api.services.sheets.v4.Sheets
import com.google.api.services.sheets.v4.SheetsScopes
import com.google.api.services.sheets.v4.model.*
import com.example.worktimetracker.data.WorkEntry
import com.example.worktimetracker.data.dailyAmount
import com.example.worktimetracker.data.hoursWorked
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GoogleSheetsManager(private val context: Context) {

    companion object {
        val SCOPES = listOf(SheetsScopes.SPREADSHEETS, DriveScopes.DRIVE_FILE)
        const val SPREADSHEET_NAME = "Табель_WorkTimeTracker"
        const val PREFS_NAME = "sheets_prefs"
        const val SPREADSHEET_ID_KEY = "spreadsheet_id"
    }

    fun getCredential(accountName: String): GoogleAccountCredential =
        GoogleAccountCredential.usingOAuth2(context, SCOPES).apply {
            selectedAccountName = accountName
        }

    private fun sheets(credential: GoogleAccountCredential) = Sheets.Builder(
        NetHttpTransport(), GsonFactory.getDefaultInstance(), credential
    ).setApplicationName("WorkTimeTracker").build()

    private fun drive(credential: GoogleAccountCredential) = Drive.Builder(
        NetHttpTransport(), GsonFactory.getDefaultInstance(), credential
    ).setApplicationName("WorkTimeTracker").build()

    // Найти существующую таблицу на Drive по имени
    private fun findSpreadsheet(credential: GoogleAccountCredential): String? {
        return try {
            val result = drive(credential).files().list()
                .setQ("name='$SPREADSHEET_NAME' and mimeType='application/vnd.google-apps.spreadsheet' and trashed=false")
                .setFields("files(id,name)")
                .execute()
            result.files?.firstOrNull()?.id
        } catch (e: Exception) {
            null
        }
    }

    // Создать новую таблицу
    private fun createSpreadsheet(credential: GoogleAccountCredential): String {
        val spreadsheet = Spreadsheet().apply {
            properties = SpreadsheetProperties().setTitle(SPREADSHEET_NAME)
            sheets = listOf(Sheet().apply {
                properties = SheetProperties().setTitle("Данные").setIndex(0)
            })
        }
        val created = sheets(credential).spreadsheets().create(spreadsheet).execute()
        return created.spreadsheetId
    }

    // Записать заголовки
    private fun writeHeaders(credential: GoogleAccountCredential, spreadsheetId: String) {
        val row = listOf("Дата", "Имя", "Начало", "Конец", "Часы", "Цена/час", "Сумма (zł)", "ID")
        val body = ValueRange().setValues(listOf(row))
        sheets(credential).spreadsheets().values()
            .update(spreadsheetId, "Данные!A1:H1", body)
            .setValueInputOption("RAW")
            .execute()
    }

    suspend fun getOrCreateSpreadsheet(credential: GoogleAccountCredential): String =
        withContext(Dispatchers.IO) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

            // Сначала ищем по имени на Drive
            val foundId = findSpreadsheet(credential)
            if (foundId != null) {
                prefs.edit().putString(SPREADSHEET_ID_KEY, foundId).apply()
                return@withContext foundId
            }

            // Создаём новую
            val newId = createSpreadsheet(credential)
            writeHeaders(credential, newId)
            prefs.edit().putString(SPREADSHEET_ID_KEY, newId).apply()
            newId
        }

    suspend fun syncEntries(
        credential: GoogleAccountCredential,
        spreadsheetId: String,
        entries: List<WorkEntry>
    ) = withContext(Dispatchers.IO) {
        val service = sheets(credential)

        // Очищаем старые данные
        service.spreadsheets().values()
            .clear(spreadsheetId, "Данные!A2:H1000", ClearValuesRequest())
            .execute()

        if (entries.isEmpty()) return@withContext

        // Формируем строки
        val rows: MutableList<List<Any>> = mutableListOf()
        entries.sortedBy { it.date }.forEach { entry ->
            val dateParts = entry.date.split("-")
            val dateStr = "${dateParts[2]}.${dateParts[1]}.${dateParts[0]}"
            val hours = entry.hoursWorked()
            val amount = entry.dailyAmount()

            rows.add(listOf(
                dateStr,
                entry.employeeName,
                entry.timeStart,
                entry.timeEnd,
                "%.2f".format(hours),
                "%.2f".format(entry.pricePerHour),
                "%.2f".format(amount),
                entry.id.toString()
            ))
        }

        // Записываем все строки одним запросом
        val body = ValueRange().setValues(rows)
        service.spreadsheets().values()
            .update(spreadsheetId, "Данные!A2:H${rows.size + 1}", body)
            .setValueInputOption("USER_ENTERED")
            .execute()
    }

    fun getSpreadsheetUrl(spreadsheetId: String) =
        "https://docs.google.com/spreadsheets/d/$spreadsheetId"
}
