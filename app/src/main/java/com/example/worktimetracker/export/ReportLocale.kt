package com.example.worktimetracker.export

enum class ReportLanguage(
    val code: String,
    val displayName: String,
    val flag: String
) {
    RUSSIAN("ru", "Русский", "🇷🇺"),
    ENGLISH("en", "English", "🇬🇧"),
    POLISH("pl", "Polski", "🇵🇱")
}

data class ReportStrings(
    val title: String,
    val day: String,
    val name: String,
    val start: String,
    val end: String,
    val hours: String,
    val amount: String,
    val totalHours: String,
    val totalAmount: String,
    val generated: String,
    val currency: String,          // "₽", "zł", "$"
    val hoursShort: String,        // "ч", "h", "g"
    val minutesShort: String,      // "м", "m", "min"
    val monthNames: List<String>
)

object ReportLocales {

    fun get(lang: ReportLanguage): ReportStrings = when (lang) {
        ReportLanguage.RUSSIAN -> ReportStrings(
            title       = "Табель рабочего времени",
            day         = "День",
            name        = "Имя",
            start       = "Начало",
            end         = "Конец",
            hours       = "Часы",
            amount      = "Сумма",
            totalHours  = "Итого часов",
            totalAmount = "Итого сумма",
            generated   = "Сформировано",
            currency    = "zł",
            hoursShort  = "ч",
            minutesShort = "м",
            monthNames  = listOf(
                "Январь","Февраль","Март","Апрель","Май","Июнь",
                "Июль","Август","Сентябрь","Октябрь","Ноябрь","Декабрь"
            )
        )
        ReportLanguage.ENGLISH -> ReportStrings(
            title       = "Work Time Report",
            day         = "Day",
            name        = "Name",
            start       = "Start",
            end         = "End",
            hours       = "Hours",
            amount      = "Amount",
            totalHours  = "Total hours",
            totalAmount = "Total amount",
            generated   = "Generated",
            currency    = "zł",
            hoursShort  = "h",
            minutesShort = "m",
            monthNames  = listOf(
                "January","February","March","April","May","June",
                "July","August","September","October","November","December"
            )
        )
        ReportLanguage.POLISH -> ReportStrings(
            title       = "Ewidencja czasu pracy",
            day         = "Dzień",
            name        = "Imię",
            start       = "Początek",
            end         = "Koniec",
            hours       = "Godziny",
            amount      = "Kwota",
            totalHours  = "Łącznie godzin",
            totalAmount = "Łącznie kwota",
            generated   = "Wygenerowano",
            currency    = "zł",
            hoursShort  = "g",
            minutesShort = "min",
            monthNames  = listOf(
                "Styczeń","Luty","Marzec","Kwiecień","Maj","Czerwiec",
                "Lipiec","Sierpień","Wrzesień","Październik","Listopad","Grudzień"
            )
        )
    }
}
