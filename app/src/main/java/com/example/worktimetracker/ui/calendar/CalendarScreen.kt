package com.example.worktimetracker.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.worktimetracker.data.WorkEntry
import com.example.worktimetracker.data.dailyAmount
import com.example.worktimetracker.data.formatHours
import com.example.worktimetracker.data.hoursWorked
import com.example.worktimetracker.export.ExportManager
import com.example.worktimetracker.sync.SyncScreen
import com.example.worktimetracker.sync.SyncViewModel
import com.example.worktimetracker.ui.theme.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(viewModel: CalendarViewModel, syncViewModel: SyncViewModel) {
    val currentMonth      by viewModel.currentMonth.collectAsState()
    val dayMap            by viewModel.dayMap.collectAsState()
    val monthTotals       by viewModel.monthTotals.collectAsState()
    val selectedDate      by viewModel.selectedDate.collectAsState()
    val editEntry         by viewModel.editEntry.collectAsState()
    val selectedDayEntries by viewModel.selectedDayEntries.collectAsState()
    val employeeNames     by viewModel.employeeNames.collectAsState()

    var showMenu by remember { mutableStateOf(false) }
    val showSync by viewModel.showSync.collectAsState()
    val allEntries by viewModel.allEntries.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var exportMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = DarkBackground,
        snackbarHost = {
            exportMessage?.let { msg ->
                Snackbar(
                    modifier = Modifier.padding(8.dp),
                    action = {
                        TextButton(onClick = { exportMessage = null }) {
                            Text("OK", color = AccentBlue)
                        }
                    },
                    containerColor = DarkSurfaceCard
                ) {
                    Text(msg, color = TextPrimary)
                }
            }
        },
        // Верхняя панель: только + и ⋮ справа
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.align(Alignment.CenterEnd),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        viewModel.selectDate(LocalDate.now())
                        viewModel.openAddEntry(LocalDate.now())
                    }) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Добавить",
                            tint = TextPrimary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(
                                Icons.Default.MoreVert,
                                contentDescription = "Меню",
                                tint = TextPrimary
                            )
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            modifier = Modifier.background(DarkSurfaceCard)
                        ) {
                            DropdownMenuItem(
                                text = { Text("Перейти к сегодня", color = TextPrimary) },
                                onClick = {
                                    showMenu = false
                                    viewModel.goToToday()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Экспорт в файл", color = TextPrimary) },
                                onClick = {
                                    showMenu = false
                                    scope.launch {
                                        val entries = viewModel.getEntriesForExport()
                                        if (entries.isEmpty()) {
                                            exportMessage = "Нет данных для экспорта"
                                            return@launch
                                        }
                                        val result = ExportManager.exportToText(
                                            context, entries, currentMonth
                                        )
                                        result.onSuccess { file ->
                                            exportMessage = "Сохранено: ${file.name}"
                                            ExportManager.shareFile(context, file)
                                        }
                                        result.onFailure {
                                            exportMessage = "Ошибка: ${it.message}"
                                        }
                                    }
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Синхронизация Google", color = TextPrimary) },
                                onClick = {
                                    showMenu = false
                                    viewModel.showSyncDialog()
                                }
                            )
                        }
                    }
                }
            }
        },
        // Нижняя панель с именем и email
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkSurface)
                    .navigationBarsPadding()
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Терехов Максим Александрович",
                        fontSize = 13.sp,
                        color = TextPrimary,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "radiomonter@gmail.com",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBackground)
                .padding(padding)
        ) {
            // Крупный заголовок: "6 . 2026"
            MonthTitle(
                month = currentMonth,
                onPrev = viewModel::previousMonth,
                onNext = viewModel::nextMonth
            )

            // Сетка календаря
            CalendarGrid(
                month = currentMonth,
                dayMap = dayMap,
                onDayClick = { viewModel.selectDate(it) }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Разделитель как на скриншоте
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFF3A3A3C))
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Итого за месяц — карточка внизу
            if (monthTotals.first > 0 || monthTotals.second > 0) {
                MonthSummaryCard(
                    totalHours = monthTotals.first,
                    totalAmount = monthTotals.second
                )
            }
        }
    }

    // Диалог дня
    if (selectedDate != null) {
        DayDialog(
            date = selectedDate!!,
            entries = selectedDayEntries,
            onAddEntry = { viewModel.openAddEntry(selectedDate!!) },
            onEditEntry = { viewModel.openEditEntry(it) },
            onDeleteEntry = { viewModel.deleteEntry(it.id) },
            onDismiss = viewModel::dismissDayDialog
        )
    }

    // Диалог добавления/редактирования
    if (editEntry != null) {
        EntryEditDialog(
            entry = editEntry!!,
            employeeNames = employeeNames,
            onSave = { viewModel.saveEntry(it) },
            onDismiss = viewModel::dismissEditDialog
        )
    }

    // Диалог синхронизации
    if (showSync) {
        SyncScreen(
            viewModel = syncViewModel,
            allEntries = allEntries,
            onDismiss = viewModel::dismissSyncDialog
        )
    }
}

// ─── Заголовок месяца ───────────────────────────────────────────────────────

@Composable
fun MonthTitle(
    month: YearMonth,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 8.dp, top = 4.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Крупный заголовок "6 . 2026"
        Text(
            text = "${month.monthValue} . ${month.year}",
            fontSize = 40.sp,
            fontWeight = FontWeight.Light,
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )
        // Стрелки навигации
        IconButton(onClick = onPrev) {
            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Пред.", tint = TextSecondary)
        }
        IconButton(onClick = onNext) {
            Icon(Icons.Default.KeyboardArrowDown, contentDescription = "След.", tint = TextSecondary)
        }
    }
}

// ─── Сетка календаря ────────────────────────────────────────────────────────

@Composable
fun CalendarGrid(
    month: YearMonth,
    dayMap: Map<String, DaySummary>,
    onDayClick: (LocalDate) -> Unit
) {
    val dateFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    val today   = LocalDate.now()

    // Заголовки дней: ВС ПН ВТ СР ЧТ ПТ СБ (как на скриншоте — неделя с воскресенья)
    val dayHeaders = listOf("ВС", "ПН", "ВТ", "СР", "ЧТ", "ПТ", "СБ")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
    ) {
        dayHeaders.forEachIndexed { index, header ->
            Text(
                text = header,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                color = if (index == 0 || index == 6) WeekendBlue else TextSecondary
            )
        }
    }

    Spacer(modifier = Modifier.height(4.dp))

    // Смещение: воскресенье = 0 (dayOfWeek: 1=Mon..7=Sun → Sun=7 → index 0)
    val firstDay = month.atDay(1)
    val startOffset = (firstDay.dayOfWeek.value % 7) // Mon=1..Sat=6, Sun=0
    val daysInMonth = month.lengthOfMonth()

    // Добавляем дни предыдущего/следующего месяца для заполнения сетки
    val prevMonth = month.minusMonths(1)
    val prevMonthDays = prevMonth.lengthOfMonth()
    val nextMonth = month.plusMonths(1)

    val cells = 42 // 6 строк × 7 = всегда полная сетка
    val rows = cells / 7

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
    ) {
        for (row in 0 until rows) {
            Row(modifier = Modifier.fillMaxWidth()) {
                for (col in 0 until 7) {
                    val cellIndex = row * 7 + col
                    val dayOffset = cellIndex - startOffset

                    when {
                        dayOffset < 0 -> {
                            // Дни предыдущего месяца
                            val prevDay = prevMonthDays + dayOffset + 1
                            DayCell(
                                modifier = Modifier.weight(1f),
                                dayNumber = prevDay,
                                isCurrentMonth = false,
                                isToday = false,
                                isWeekend = col == 0 || col == 6,
                                hasData = false,
                                hasDot = false,
                                onClick = {}
                            )
                        }
                        dayOffset >= daysInMonth -> {
                            // Дни следующего месяца
                            val nextDay = dayOffset - daysInMonth + 1
                            if (nextDay <= 7) { // показываем только первую строку след. месяца
                                DayCell(
                                    modifier = Modifier.weight(1f),
                                    dayNumber = nextDay,
                                    isCurrentMonth = false,
                                    isToday = false,
                                    isWeekend = col == 0 || col == 6,
                                    hasData = false,
                                    hasDot = false,
                                    onClick = {}
                                )
                            } else {
                                Box(modifier = Modifier.weight(1f).height(48.dp))
                            }
                        }
                        else -> {
                            val date    = month.atDay(dayOffset + 1)
                            val dateStr = date.format(dateFmt)
                            val summary = dayMap[dateStr]
                            val isToday = date == today

                            DayCell(
                                modifier = Modifier.weight(1f),
                                dayNumber = dayOffset + 1,
                                isCurrentMonth = true,
                                isToday = isToday,
                                isWeekend = col == 0 || col == 6,
                                hasData = summary != null && summary.totalHours > 0,
                                hasDot = summary != null && summary.totalHours > 0,
                                hoursText = summary?.let { "%.1fч".format(it.totalHours) },
                                onClick = { onDayClick(date) }
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun DayCell(
    modifier: Modifier = Modifier,
    dayNumber: Int,
    isCurrentMonth: Boolean,
    isToday: Boolean,
    isWeekend: Boolean,
    hasData: Boolean,
    hasDot: Boolean,
    hoursText: String? = null,
    onClick: () -> Unit
) {
    val textColor = when {
        !isCurrentMonth -> TextDisabled
        isWeekend       -> WeekendBlue
        else            -> TextPrimary
    }

    Box(
        modifier = modifier
            .height(48.dp)
            .clickable(enabled = isCurrentMonth, onClick = onClick),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Число дня — если сегодня, то синий кружок
            Box(
                modifier = Modifier.size(34.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isToday) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(AccentBlue)
                    )
                }
                Text(
                    text = dayNumber.toString(),
                    fontSize = 18.sp,
                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                    color = if (isToday) Color.White else textColor,
                    textAlign = TextAlign.Center
                )
            }
            // Точка под числом если есть данные
            if (hasDot && isCurrentMonth) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(if (isWeekend) WeekendBlue else TextSecondary)
                )
            }
        }
    }
}

// ─── Карточка-подсказка внизу (итого за месяц) ──────────────────────────────

@Composable
fun MonthSummaryCard(totalHours: Double, totalAmount: Double) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(GreenHours)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Итого часов", fontSize = 13.sp, color = TextSecondary)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = totalHours.formatHours(),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(48.dp)
                    .background(Color(0xFF3A3A3C))
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(AmountColor)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Итого сумма", fontSize = 13.sp, color = TextSecondary)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "%.0f ₽".format(totalAmount),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
        }
    }
}

// ─── Диалог дня ─────────────────────────────────────────────────────────────

@Composable
fun DayDialog(
    date: LocalDate,
    entries: List<WorkEntry>,
    onAddEntry: () -> Unit,
    onEditEntry: (WorkEntry) -> Unit,
    onDeleteEntry: (WorkEntry) -> Unit,
    onDismiss: () -> Unit
) {
    val dayFmt      = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("ru"))
    val totalHours  = entries.sumOf { it.hoursWorked() }
    val totalAmount = entries.sumOf { it.dailyAmount() }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurfaceCard,
        titleContentColor = TextPrimary,
        textContentColor = TextPrimary,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    date.format(dayFmt),
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                IconButton(onClick = onAddEntry) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Добавить",
                        tint = AccentBlue
                    )
                }
            }
        },
        text = {
            Column {
                if (entries.isEmpty()) {
                    Text(
                        "Нет записей. Нажмите + чтобы добавить.",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                } else {
                    // Шапка таблицы
                    TableHeader()
                    Divider(color = Color(0xFF3A3A3C))
                    LazyColumn(modifier = Modifier.heightIn(max = 280.dp)) {
                        items(entries) { entry ->
                            EntryRow(
                                entry = entry,
                                onEdit = { onEditEntry(entry) },
                                onDelete = { onDeleteEntry(entry) }
                            )
                            Divider(color = Color(0xFF2C2C2E), thickness = 0.5.dp)
                        }
                    }
                    Divider(color = Color(0xFF3A3A3C))
                    // Итого за день
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF1C1C1E))
                            .padding(horizontal = 4.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Итого:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextPrimary)
                        Text(totalHours.formatHours(), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GreenHours)
                        Text("%.2f ₽".format(totalAmount), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AmountColor)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Закрыть", color = AccentBlue)
            }
        }
    )
}

@Composable
fun TableHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF1C1C1E))
            .padding(horizontal = 4.dp, vertical = 4.dp)
    ) {
        Text("Имя",    modifier = Modifier.weight(2f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
        Text("Нач.",   modifier = Modifier.weight(1f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary, textAlign = TextAlign.Center)
        Text("Оконч.", modifier = Modifier.weight(1f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary, textAlign = TextAlign.Center)
        Text("Часы",   modifier = Modifier.weight(1f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary, textAlign = TextAlign.Center)
        Text("Сумма",  modifier = Modifier.weight(1.5f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary, textAlign = TextAlign.End)
        Spacer(modifier = Modifier.width(32.dp))
    }
}

@Composable
fun EntryRow(
    entry: WorkEntry,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(entry.employeeName, modifier = Modifier.weight(2f), fontSize = 12.sp, color = TextPrimary, maxLines = 1)
        Text(entry.timeStart,    modifier = Modifier.weight(1f),  fontSize = 12.sp, color = TextPrimary, textAlign = TextAlign.Center)
        Text(entry.timeEnd,      modifier = Modifier.weight(1f),  fontSize = 12.sp, color = TextPrimary, textAlign = TextAlign.Center)
        Text(
            entry.hoursWorked().formatHours(),
            modifier = Modifier.weight(1f),
            fontSize = 12.sp,
            color = GreenHours,
            textAlign = TextAlign.Center
        )
        Text(
            "%.0f₽".format(entry.dailyAmount()),
            modifier = Modifier.weight(1.5f),
            fontSize = 12.sp,
            color = AmountColor,
            textAlign = TextAlign.End
        )
        IconButton(
            onClick = onDelete,
            modifier = Modifier.size(28.dp)
        ) {
            Icon(
                Icons.Default.Delete,
                contentDescription = "Удалить",
                tint = Color(0xFFFF453A),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

// ─── Диалог добавления/редактирования ───────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryEditDialog(
    entry: WorkEntry,
    employeeNames: List<String>,
    onSave: (WorkEntry) -> Unit,
    onDismiss: () -> Unit
) {
    var name         by remember { mutableStateOf(entry.employeeName) }
    var timeStart    by remember { mutableStateOf(entry.timeStart) }
    var timeEnd      by remember { mutableStateOf(entry.timeEnd) }
    var price        by remember { mutableStateOf(if (entry.pricePerHour > 0) entry.pricePerHour.toString() else "") }
    var nameExpanded by remember { mutableStateOf(false) }

    val filteredNames = employeeNames.filter {
        it.contains(name, ignoreCase = true) && it != name
    }

    val timeRegex  = Regex("^([01]?\\d|2[0-3]):[0-5]\\d$")
    val startValid = timeStart.matches(timeRegex)
    val endValid   = timeEnd.matches(timeRegex)
    val nameValid  = name.isNotBlank()
    val priceValid = price.toDoubleOrNull()?.let { it >= 0 } ?: false
    val canSave    = nameValid && startValid && endValid && priceValid

    val previewHours = if (startValid && endValid) {
        entry.copy(timeStart = timeStart, timeEnd = timeEnd).hoursWorked()
    } else 0.0
    val previewAmount = if (canSave) previewHours * (price.toDoubleOrNull() ?: 0.0) else 0.0

    // Цвета полей
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor     = TextPrimary,
        unfocusedTextColor   = TextPrimary,
        focusedBorderColor   = AccentBlue,
        unfocusedBorderColor = Color(0xFF3A3A3C),
        focusedLabelColor    = AccentBlue,
        unfocusedLabelColor  = TextSecondary,
        cursorColor          = AccentBlue,
        errorBorderColor     = Color(0xFFFF453A),
        errorLabelColor      = Color(0xFFFF453A)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurfaceCard,
        titleContentColor = TextPrimary,
        title = {
            Text(
                if (entry.id == 0) "Новая запись" else "Редактировать",
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                // Имя
                Box {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            nameExpanded = filteredNames.isNotEmpty()
                        },
                        label = { Text("Имя") },
                        isError = !nameValid && name.isNotEmpty(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = fieldColors
                    )
                    DropdownMenu(
                        expanded = nameExpanded && filteredNames.isNotEmpty(),
                        onDismissRequest = { nameExpanded = false },
                        modifier = Modifier.background(DarkSurfaceCard)
                    ) {
                        filteredNames.forEach { n ->
                            DropdownMenuItem(
                                text = { Text(n, color = TextPrimary) },
                                onClick = { name = n; nameExpanded = false }
                            )
                        }
                    }
                }

                // Время начала и окончания
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = timeStart,
                        onValueChange = { if (it.length <= 5) timeStart = it },
                        label = { Text("Начало") },
                        placeholder = { Text("09:00", color = TextSecondary) },
                        isError = timeStart.isNotEmpty() && !startValid,
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = fieldColors
                    )
                    OutlinedTextField(
                        value = timeEnd,
                        onValueChange = { if (it.length <= 5) timeEnd = it },
                        label = { Text("Конец") },
                        placeholder = { Text("18:00", color = TextSecondary) },
                        isError = timeEnd.isNotEmpty() && !endValid,
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = fieldColors
                    )
                }

                // Цена за час
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Цена за час (₽)") },
                    isError = price.isNotEmpty() && !priceValid,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors
                )

                // Предпросмотр
                if (startValid && endValid) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Итого часов:", fontSize = 13.sp, color = TextSecondary)
                                Text(previewHours.formatHours(), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GreenHours)
                            }
                            if (priceValid && (price.toDoubleOrNull() ?: 0.0) > 0) {
                                Spacer(Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Сумма:", fontSize = 13.sp, color = TextSecondary)
                                    Text("%.2f ₽".format(previewAmount), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AmountColor)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        entry.copy(
                            employeeName = name.trim(),
                            timeStart    = timeStart,
                            timeEnd      = timeEnd,
                            pricePerHour = price.toDoubleOrNull() ?: 0.0
                        )
                    )
                },
                enabled = canSave,
                colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
            ) {
                Text("Сохранить", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена", color = TextSecondary)
            }
        }
    )
}
