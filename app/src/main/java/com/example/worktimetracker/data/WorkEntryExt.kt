package com.example.worktimetracker.data

import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.Duration

private val timeFmt = DateTimeFormatter.ofPattern("HH:mm")

/**
 * Вычисляет количество отработанных часов (дробное число).
 * Поддерживает переход через полночь.
 */
fun WorkEntry.hoursWorked(): Double {
    return try {
        val start = LocalTime.parse(timeStart, timeFmt)
        val end = LocalTime.parse(timeEnd, timeFmt)
        val minutes = if (end >= start) {
            Duration.between(start, end).toMinutes()
        } else {
            // Ночная смена: переход через полночь
            Duration.between(start, LocalTime.MIDNIGHT).toMinutes() +
            Duration.between(LocalTime.MIDNIGHT, end).toMinutes() + 24 * 60
        }
        minutes / 60.0
    } catch (e: Exception) {
        0.0
    }
}

/** Сумма за день = часы * цена */
fun WorkEntry.dailyAmount(): Double = hoursWorked() * pricePerHour

/** Форматирует часы: 8.5 → "8ч 30м" */
fun Double.formatHours(): String {
    val totalMinutes = (this * 60).toLong()
    val h = totalMinutes / 60
    val m = totalMinutes % 60
    return if (m == 0L) "${h}ч" else "${h}ч ${m}м"
}
