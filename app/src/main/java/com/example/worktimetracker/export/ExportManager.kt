package com.example.worktimetracker.export

import android.content.Context
import android.content.Intent
import android.os.Environment
import androidx.core.content.FileProvider
import com.example.worktimetracker.data.WorkEntry
import com.example.worktimetracker.data.dailyAmount
import com.example.worktimetracker.data.hoursWorked
import java.io.File
import java.io.FileWriter
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter

object ExportManager {

    fun exportToText(
        context: Context,
        entries: List<WorkEntry>,
        month: YearMonth
    ): Result<File> {
        return try {
            val sb = StringBuilder()

            // Три секции подряд
            sb.append(buildSection(entries, month, ReportLanguage.RUSSIAN))
            sb.appendLine()
            sb.appendLine()
            sb.append(buildSection(entries, month, ReportLanguage.ENGLISH))
            sb.appendLine()
            sb.appendLine()
            sb.append(buildSection(entries, month, ReportLanguage.POLISH))

            // Сохраняем файл
            val monthNameRu = ReportLocales.get(ReportLanguage.RUSSIAN)
                .monthNames[month.monthValue - 1]
            val fileName = "Табель_${monthNameRu}_${month.year}.txt"

            val dir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS),
                "Табель"
            )
            if (!dir.exists()) dir.mkdirs()

            val file = File(dir, fileName)
            FileWriter(file, false).use { it.write(sb.toString()) }

            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun buildSection(
        entries: List<WorkEntry>,
        month: YearMonth,
        language: ReportLanguage
    ): String {
        val s = ReportLocales.get(language)
        val line = "=".repeat(64)
        val divider = "-".repeat(64)
        val sb = StringBuilder()

        val monthName = s.monthNames[month.monthValue - 1]

        // Заголовок секции
        sb.appendLine("$line")
        sb.appendLine("  ${language.flag}  ${language.displayName.uppercase()}")
        sb.appendLine(line)
        sb.appendLine(s.title)
        sb.appendLine("$monthName ${month.year}")
        sb.appendLine(line)

        // Шапка таблицы
        sb.appendLine(
            "%-6s | %-16s | %-7s | %-7s | %-8s | %s"
                .format(s.day, s.name, s.start, s.end, s.hours, s.amount)
        )
        sb.appendLine(divider)

        // Данные
        val dateFmt = DateTimeFormatter.ofPattern("dd.MM")
        val grouped = entries.groupBy { it.date }.toSortedMap()

        var totalHours = 0.0
        var totalAmount = 0.0

        grouped.forEach { (dateStr, dayEntries) ->
            val date = java.time.LocalDate.parse(dateStr)
            val dayLabel = date.format(dateFmt)

            dayEntries.forEach { entry ->
                val h = entry.hoursWorked()
                val a = entry.dailyAmount()
                totalHours += h
                totalAmount += a

                val totalMinutes = (h * 60).toLong()
                val hh = totalMinutes / 60
                val mm = totalMinutes % 60
                val hoursStr = if (mm == 0L) "${hh}${s.hoursShort}"
                               else "${hh}${s.hoursShort} ${mm}${s.minutesShort}"

                sb.appendLine(
                    "%-6s | %-16s | %-7s | %-7s | %-8s | %.2f %s"
                        .format(
                            dayLabel,
                            entry.employeeName.take(16),
                            entry.timeStart,
                            entry.timeEnd,
                            hoursStr,
                            a,
                            s.currency
                        )
                )
            }
        }

        // Итого
        val totalMinutes = (totalHours * 60).toLong()
        val th = totalMinutes / 60
        val tm = totalMinutes % 60
        val totalHoursStr = if (tm == 0L) "${th}${s.hoursShort}"
                            else "${th}${s.hoursShort} ${tm}${s.minutesShort}"

        sb.appendLine(line)
        sb.appendLine("${s.totalHours}:  $totalHoursStr")
        sb.appendLine("${s.totalAmount}:  %.2f %s".format(totalAmount, s.currency))
        sb.appendLine(line)

        val now = LocalDateTime.now()
            .format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
        sb.appendLine("${s.generated}: $now")

        return sb.toString()
    }

    fun shareFile(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Табель рабочего времени")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Отправить табель"))
    }
}
