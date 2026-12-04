package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.DictionaryAndToolsCatalog
import com.example.data.curriculum.UnitCategory
import com.example.data.curriculum.UnitConverterEngine
import com.example.data.model.CalcHistoryEntry
import com.example.data.model.HomeworkTask
import com.example.data.model.LessonProgress
import com.example.data.model.NoteColorKey
import com.example.data.model.QuizResultRecord
import com.example.data.model.StudyNote
import com.example.data.model.TaskPriority
import com.example.data.model.UserProfile
import com.example.ui.StudyTimerState
import com.example.ui.theme.CoralRed
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OrangeTertiary
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.VioletSecondary
import java.util.Locale

enum class ToolDestination(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color
) {
    HUB("Инструменты", "Все учебные помощники", Icons.Filled.Calculate, SkyBluePrimary),
    STUDY_BOTS("Боты-помощники", "Решатели задач без ИИ (офлайн)", Icons.Filled.SmartToy, SkyBluePrimary),
    FLASHCARDS("Флеш-карточки", "Карточки для запоминания", Icons.Filled.Style, EmeraldGreen),
    FORMULAS("Формулы и шпаргалки", "Сборник правил по 12 предметам", Icons.Filled.Functions, VioletSecondary),
    CALCULATOR("Калькулятор", "Выражения, скобки, % и история", Icons.Filled.Calculate, SkyBluePrimary),
    NOTES("Заметки", "Цветные конспекты и поиск", Icons.Filled.Description, VioletSecondary),
    MULTIPLICATION("Таблица умножения", "Таблица 1–12 и тренажёр", Icons.Filled.GridOn, EmeraldGreen),
    CONVERTER("Конвертер величин", "Длина, масса, время, скорость, данные", Icons.Filled.SwapHoriz, OrangeTertiary),
    DICTIONARY("Школьный словарь", "Термины и формулы по предметам", Icons.Filled.Book, Color(0xFF0EA5E9)),
    TIMER("Таймер учёбы", "Фокус-сессии и Помодоро", Icons.Filled.Timer, CoralRed),
    HOMEWORK("Планер ДЗ", "Домашние задания и выполненные", Icons.Filled.Checklist, EmeraldGreen),
    CALENDAR("Учебный календарь", "Расписание месяца и дедлайны", Icons.Filled.CalendarMonth, SkyBluePrimary),
    RANDOM_TASK("Случайная задача", "Генератор разминки по предметам", Icons.Filled.Casino, VioletSecondary),
    STATISTICS("Статистика", "Успеваемость, баллы и точность", Icons.Filled.BarChart, SunnyAmber)
}

@Composable
fun ToolsRouterScreen(
    activeTool: ToolDestination,
    onSelectTool: (ToolDestination) -> Unit,
    profile: UserProfile?,
    lessonProgress: List<LessonProgress>,
    quizResults: List<QuizResultRecord>,
    notes: List<StudyNote>,
    homework: List<HomeworkTask>,
    calcExpression: String,
    calcPreview: String,
    calcError: String?,
    calcHistory: List<CalcHistoryEntry>,
    timerState: StudyTimerState,
    onCalcInput: (String) -> Unit,
    onSelectCalcHistory: (String) -> Unit,
    onClearCalcHistory: () -> Unit,
    onSaveNote: (String?, String, String, String, NoteColorKey, Boolean) -> Unit,
    onToggleNotePin: (String, Boolean) -> Unit,
    onDeleteNote: (String) -> Unit,
    onSetTimerPreset: (Int) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onAddHomework: (String, String, String, TaskPriority) -> Unit,
    onToggleHomework: (String, Boolean) -> Unit,
    onDeleteHomework: (String) -> Unit
) {
    if (activeTool != ToolDestination.HUB) {
        BackHandler { onSelectTool(ToolDestination.HUB) }
    }

    when (activeTool) {
        ToolDestination.HUB -> ToolsHubGridScreen(
            pendingHomeworkCount = homework.count { !it.completed },
            notesCount = notes.size,
            onSelectTool = onSelectTool
        )
        ToolDestination.STUDY_BOTS -> OfflineStudyBotsTool(
            onBack = { onSelectTool(ToolDestination.HUB) }
        )
        ToolDestination.FLASHCARDS -> FlashcardsTool(
            onBack = { onSelectTool(ToolDestination.HUB) }
        )
        ToolDestination.FORMULAS -> FormulasSheetTool(
            onBack = { onSelectTool(ToolDestination.HUB) }
        )
        ToolDestination.CALCULATOR -> CalculatorScreen(
            expression = calcExpression,
            preview = calcPreview,
            error = calcError,
            history = calcHistory,
            onBack = { onSelectTool(ToolDestination.HUB) },
            onInput = onCalcInput,
            onSelectHistory = onSelectCalcHistory,
            onClearHistory = onClearCalcHistory
        )
        ToolDestination.NOTES -> NotesScreen(
            notes = notes,
            onBack = { onSelectTool(ToolDestination.HUB) },
            onSaveNote = onSaveNote,
            onTogglePin = onToggleNotePin,
            onDeleteNote = onDeleteNote
        )
        ToolDestination.MULTIPLICATION -> MultiplicationTableTool(
            onBack = { onSelectTool(ToolDestination.HUB) }
        )
        ToolDestination.CONVERTER -> UnitConverterTool(
            onBack = { onSelectTool(ToolDestination.HUB) }
        )
        ToolDestination.DICTIONARY -> DictionaryTool(
            onBack = { onSelectTool(ToolDestination.HUB) }
        )
        ToolDestination.TIMER -> StudyTimerTool(
            timerState = timerState,
            onBack = { onSelectTool(ToolDestination.HUB) },
            onSetPreset = onSetTimerPreset,
            onToggle = onToggleTimer,
            onReset = onResetTimer
        )
        ToolDestination.HOMEWORK -> HomeworkPlannerTool(
            homework = homework,
            onBack = { onSelectTool(ToolDestination.HUB) },
            onAddHomework = onAddHomework,
            onToggleHomework = onToggleHomework,
            onDeleteHomework = onDeleteHomework
        )
        ToolDestination.CALENDAR -> StudyCalendarTool(
            homework = homework,
            quizResults = quizResults,
            onBack = { onSelectTool(ToolDestination.HUB) }
        )
        ToolDestination.RANDOM_TASK -> RandomTaskGeneratorTool(
            onBack = { onSelectTool(ToolDestination.HUB) }
        )
        ToolDestination.STATISTICS -> PerformanceStatsTool(
            profile = profile,
            lessonProgress = lessonProgress,
            quizResults = quizResults,
            homework = homework,
            onBack = { onSelectTool(ToolDestination.HUB) }
        )
    }
}

@Composable
private fun ToolsHubGridScreen(
    pendingHomeworkCount: Int,
    notesCount: Int,
    onSelectTool: (ToolDestination) -> Unit
) {
    val tools = remember { ToolDestination.entries.filter { it != ToolDestination.HUB } }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Инструменты школьника", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Калькулятор, заметки, тренажёры, планер ДЗ и статистика учёбы",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(tools.chunked(2)) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { tool ->
                    val badge = when (tool) {
                        ToolDestination.NOTES -> "$notesCount"
                        ToolDestination.HOMEWORK -> "$pendingHomeworkCount актив."
                        else -> null
                    }
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(142.dp)
                            .testTag("tool_card_${tool.name.lowercase()}")
                            .clickable { onSelectTool(tool) }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(tool.accent.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(tool.icon, contentDescription = null, tint = tool.accent, modifier = Modifier.size(24.dp))
                                }
                                if (badge != null) {
                                    Surface(
                                        color = tool.accent.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = badge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = tool.accent,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            Column {
                                Text(
                                    text = tool.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = tool.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun MultiplicationTableTool(onBack: () -> Unit) {
    var selectedBase by remember { mutableIntStateOf(6) }
    var drillA by remember { mutableIntStateOf((2..12).random()) }
    var drillB by remember { mutableIntStateOf((2..12).random()) }
    var drillInput by remember { mutableStateOf("") }
    var drillFeedback by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ToolTopHeader(title = "Таблица умножения 1–12", onBack = onBack)
        }

        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Быстрая тренировка", style = MaterialTheme.typography.titleMedium, color = EmeraldGreen)
                    Text(
                        text = "$drillA × $drillB = ?",
                        style = MaterialTheme.typography.displaySmall.copy(fontFamily = JetBrainsMonoFontFamily)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = drillInput,
                            onValueChange = { drillInput = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Ответ") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                val ans = drillInput.toIntOrNull()
                                val expected = drillA * drillB
                                if (ans == expected) {
                                    drillFeedback = "Верно! $drillA × $drillB = $expected"
                                    drillA = (2..12).random()
                                    drillB = (2..12).random()
                                    drillInput = ""
                                } else {
                                    drillFeedback = "Попробуй ещё раз: $drillA × $drillB = $expected"
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                            modifier = Modifier.height(54.dp)
                        ) {
                            Text("Проверить")
                        }
                    }
                    if (drillFeedback != null) {
                        Text(
                            text = drillFeedback.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (drillFeedback!!.startsWith("Верно")) EmeraldGreen else OrangeTertiary
                        )
                    }
                }
            }
        }

        item {
            Text("Выбери столбец для изучения", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items((1..12).toList()) { num ->
                    FilterChip(
                        selected = num == selectedBase,
                        onClick = { selectedBase = num },
                        label = { Text("× $num") }
                    )
                }
            }
        }

        items((1..12).toList()) { multiplier ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$selectedBase × $multiplier",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily)
                    )
                    Text(
                        text = "= ${selectedBase * multiplier}",
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = SkyBluePrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun UnitConverterTool(onBack: () -> Unit) {
    var category by remember { mutableStateOf(UnitCategory.LENGTH) }
    val units = remember(category) { UnitConverterEngine.unitsByCategory[category].orEmpty() }
    var fromCode by remember(category) { mutableStateOf(units.firstOrNull()?.code.orEmpty()) }
    var toCode by remember(category) { mutableStateOf(units.getOrNull(1)?.code ?: fromCode) }
    var rawValue by remember { mutableStateOf("100") }

    val numeric = rawValue.replace(",", ".").toDoubleOrNull()
    val converted = remember(category, numeric, fromCode, toCode) {
        numeric?.let { UnitConverterEngine.convert(category, it, fromCode, toCode) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { ToolTopHeader(title = "Конвертер величин", onBack = onBack) }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                UnitCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = cat == category,
                        onClick = { category = cat },
                        label = { Text(cat.titleRu) }
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = rawValue,
                        onValueChange = { rawValue = it },
                        label = { Text("Исходное значение") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Из единицы:", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(units) { u ->
                            FilterChip(
                                selected = u.code == fromCode,
                                onClick = { fromCode = u.code },
                                label = { Text(u.labelRu) }
                            )
                        }
                    }
                    Text("В единицу:", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(units) { u ->
                            FilterChip(
                                selected = u.code == toCode,
                                onClick = { toCode = u.code },
                                label = { Text(u.labelRu) }
                            )
                        }
                    }
                    Surface(
                        color = OrangeTertiary.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Результат", style = MaterialTheme.typography.labelMedium, color = OrangeTertiary)
                            Text(
                                text = if (converted != null) {
                                    String.format(Locale.US, "%.6f", converted).trimEnd('0').trimEnd('.')
                                } else {
                                    "Введите корректное число"
                                },
                                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DictionaryTool(onBack: () -> Unit) {
    var query by remember { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf("Все") }
    val subjects = remember {
        listOf("Все") + DictionaryAndToolsCatalog.dictionaryEntries.map { it.subjectTitle }.distinct()
    }
    val filtered = remember(query, selectedSubject) {
        val q = query.trim().lowercase()
        DictionaryAndToolsCatalog.dictionaryEntries.filter { entry ->
            val matchSub = selectedSubject == "Все" || entry.subjectTitle == selectedSubject
            val matchQ = q.isEmpty() ||
                entry.term.lowercase().contains(q) ||
                entry.definition.lowercase().contains(q) ||
                entry.formulaOrExample.lowercase().contains(q)
            matchSub && matchQ
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { ToolTopHeader(title = "Школьный словарь терминов", onBack = onBack) }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Найти термин или формулу") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(subjects) { subj ->
                    FilterChip(
                        selected = subj == selectedSubject,
                        onClick = { selectedSubject = subj },
                        label = { Text(subj) }
                    )
                }
            }
        }
        items(filtered, key = { it.id }) { entry ->
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        color = SkyBluePrimary.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = entry.subjectTitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = SkyBluePrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(entry.term, style = MaterialTheme.typography.titleLarge)
                    Text(entry.definition, style = MaterialTheme.typography.bodyMedium)
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = entry.formulaOrExample,
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = VioletSecondary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StudyTimerTool(
    timerState: StudyTimerState,
    onBack: () -> Unit,
    onSetPreset: (Int) -> Unit,
    onToggle: () -> Unit,
    onReset: () -> Unit
) {
    val totalSec = (timerState.presetMinutes * 60).coerceAtLeast(1)
    val progress = 1f - (timerState.remainingSeconds.toFloat() / totalSec.toFloat())
    val mins = timerState.remainingSeconds / 60
    val secs = timerState.remainingSeconds % 60
    val timeLabel = String.format(Locale.US, "%02d:%02d", mins, secs)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { ToolTopHeader(title = "Таймер фокус-учёбы", onBack = onBack) }
        item {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = if (timerState.isRunning) "Идёт учебная сессия" else "Готов к занятию",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (timerState.isRunning) EmeraldGreen else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Box(
                        modifier = Modifier
                            .size(190.dp)
                            .clip(CircleShape)
                            .background(SkyBluePrimary.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = timeLabel,
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = SkyBluePrimary,
                            textAlign = TextAlign.Center
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        color = CoralRed,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = onToggle,
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (timerState.isRunning) OrangeTertiary else EmeraldGreen
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("timer_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (timerState.isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (timerState.isRunning) "Пауза" else "Старт")
                        }
                        OutlinedButton(
                            onClick = onReset,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.height(54.dp)
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Сброс")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Сброс")
                        }
                    }
                }
            }
        }
        item {
            Text("Режимы времени", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(15, 25, 45).forEach { preset ->
                    FilterChip(
                        selected = timerState.presetMinutes == preset,
                        onClick = { onSetPreset(preset) },
                        label = { Text("$preset мин") }
                    )
                }
            }
        }
    }
}

@Composable
internal fun ToolTopHeader(title: String, onBack: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
        }
        Text(title, style = MaterialTheme.typography.headlineSmall)
    }
}
