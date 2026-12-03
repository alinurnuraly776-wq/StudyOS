package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.QuestionBank
import com.example.data.curriculum.QuizQuestion
import com.example.data.curriculum.SubjectsCatalog
import com.example.data.model.HomeworkTask
import com.example.data.model.LessonProgress
import com.example.data.model.QuizResultRecord
import com.example.data.model.TaskPriority
import com.example.data.model.UserProfile
import com.example.ui.theme.CoralRed
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.OrangeTertiary
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.VioletSecondary
import java.util.Calendar

@Composable
fun HomeworkPlannerTool(
    homework: List<HomeworkTask>,
    onBack: () -> Unit,
    onAddHomework: (title: String, subjectTitle: String, dueDateLabel: String, priority: TaskPriority) -> Unit,
    onToggleHomework: (taskId: String, completed: Boolean) -> Unit,
    onDeleteHomework: (taskId: String) -> Unit
) {
    var showCompletedTab by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }

    val activeTasks = remember(homework) { homework.filter { !it.completed } }
    val completedTasks = remember(homework) { homework.filter { it.completed } }
    val visibleTasks = if (showCompletedTab) completedTasks else activeTasks

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = EmeraldGreen,
                contentColor = Color.White,
                modifier = Modifier.testTag("add_homework_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Добавить домашнее задание")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { ToolTopHeader(title = "Планер домашних заданий", onBack = onBack) }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(
                        selected = !showCompletedTab,
                        onClick = { showCompletedTab = false },
                        label = { Text("Активные (${activeTasks.size})") }
                    )
                    FilterChip(
                        selected = showCompletedTab,
                        onClick = { showCompletedTab = true },
                        label = { Text("Выполненные (${completedTasks.size})") }
                    )
                }
            }

            if (visibleTasks.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (showCompletedTab) "Пока нет выполненных заданий" else "Все домашние задания выполнены!",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Нажмите «+», чтобы добавить новое задание на сегодня или завтра.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(visibleTasks, key = { it.id }) { task ->
                    val priority = TaskPriority.fromRaw(task.priority)
                    val priorityColor = when (priority) {
                        TaskPriority.HIGH -> CoralRed
                        TaskPriority.MEDIUM -> OrangeTertiary
                        TaskPriority.LOW -> SkyBluePrimary
                    }
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = task.completed,
                                onCheckedChange = { checked -> onToggleHomework(task.id, checked) }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = task.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "${task.subjectTitle} • ${task.dueDateLabel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = priority.labelRu,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = priorityColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            IconButton(
                                onClick = { onDeleteHomework(task.id) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "Удалить", tint = CoralRed)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddHomeworkDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { title, subj, due, priority ->
                onAddHomework(title, subj, due, priority)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AddHomeworkDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String, TaskPriority) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("Алгебра") }
    var dueLabel by remember { mutableStateOf("Сегодня") }
    var priority by remember { mutableStateOf(TaskPriority.MEDIUM) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новое домашнее задание") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Что нужно сделать?") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Предмет", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(SubjectsCatalog.subjects) { s ->
                        FilterChip(
                            selected = s.title == subject,
                            onClick = { subject = s.title },
                            label = { Text(s.shortTitle) }
                        )
                    }
                }
                Text("Срок", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Сегодня", "Завтра", "На неделе").forEach { d ->
                        FilterChip(
                            selected = dueLabel == d,
                            onClick = { dueLabel = d },
                            label = { Text(d) }
                        )
                    }
                }
                Text("Приоритет", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TaskPriority.entries.forEach { p ->
                        FilterChip(
                            selected = p == priority,
                            onClick = { priority = p },
                            label = { Text(p.labelRu) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(title, subject, dueLabel, priority) },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
            ) {
                Text("Добавить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}

@Composable
fun StudyCalendarTool(
    homework: List<HomeworkTask>,
    quizResults: List<QuizResultRecord>,
    onBack: () -> Unit
) {
    val calendar = remember { Calendar.getInstance() }
    val today = remember { calendar.get(Calendar.DAY_OF_MONTH) }
    val daysInMonth = remember { calendar.getActualMaximum(Calendar.DAY_OF_MONTH) }
    val monthNames = remember {
        listOf(
            "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
            "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"
        )
    }
    val currentMonthLabel = monthNames.getOrElse(calendar.get(Calendar.MONTH)) { "Месяц" }
    var selectedDay by remember { mutableIntStateOf(today) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { ToolTopHeader(title = "Учебный календарь", onBack = onBack) }
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "$currentMonthLabel ${calendar.get(Calendar.YEAR)}",
                        style = MaterialTheme.typography.titleLarge,
                        color = SkyBluePrimary
                    )
                    val rows = (1..daysInMonth).toList().chunked(7)
                    rows.forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            week.forEach { day ->
                                val isToday = day == today
                                val isSelected = day == selectedDay
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isSelected -> SkyBluePrimary
                                                isToday -> SkyBluePrimary.copy(alpha = 0.18f)
                                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                            }
                                        )
                                        .clickable { selectedDay = day },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$day",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            repeat(7 - week.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "План на $selectedDay $currentMonthLabel",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Активных домашних заданий: ${homework.count { !it.completed }} • Пройдено тестов всего: ${quizResults.size}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    homework.filter { !it.completed }.take(4).forEach { task ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldGreen, modifier = Modifier.size(18.dp))
                            Text("${task.subjectTitle}: ${task.title} (${task.dueDateLabel})", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RandomTaskGeneratorTool(onBack: () -> Unit) {
    var selectedSubject by remember { mutableStateOf("algebra") }
    var currentQuestion by remember {
        mutableStateOf<QuizQuestion?>(
            QuestionBank.buildTestSession(subjectId = "algebra", questionCount = 1).firstOrNull()
        )
    }
    var showAnswer by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { ToolTopHeader(title = "Генератор случайных задач", onBack = onBack) }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SubjectsCatalog.subjects) { subject ->
                    FilterChip(
                        selected = subject.id == selectedSubject,
                        onClick = {
                            selectedSubject = subject.id
                            currentQuestion = QuestionBank.buildTestSession(subjectId = subject.id, questionCount = 1).firstOrNull()
                            showAnswer = false
                        },
                        label = { Text(subject.shortTitle) }
                    )
                }
            }
        }
        item {
            val q = currentQuestion
            if (q != null) {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            color = VioletSecondary.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "${SubjectsCatalog.findSubject(q.subjectId).title} • ${q.grade} класс",
                                style = MaterialTheme.typography.labelMedium,
                                color = VioletSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(q.prompt, style = MaterialTheme.typography.titleLarge)
                        q.options.forEachIndexed { idx, opt ->
                            val isAnswer = showAnswer && idx == q.correctIndex
                            Surface(
                                color = if (isAnswer) EmeraldGreen.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "${'А' + idx}) $opt",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (isAnswer) EmeraldGreen else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (isAnswer) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                        if (showAnswer) {
                            Surface(
                                color = SkyBluePrimary.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Разбор: ${q.explanation}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showAnswer = !showAnswer },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (showAnswer) "Скрыть" else "Ответ")
                            }
                            Button(
                                onClick = {
                                    currentQuestion = QuestionBank.buildTestSession(subjectId = selectedSubject, questionCount = 1).firstOrNull()
                                    showAnswer = false
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = VioletSecondary),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Filled.Casino, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Новая")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PerformanceStatsTool(
    profile: UserProfile?,
    lessonProgress: List<LessonProgress>,
    quizResults: List<QuizResultRecord>,
    homework: List<HomeworkTask>,
    onBack: () -> Unit
) {
    val completedLessons = lessonProgress.count { it.completed }
    val totalLessons = SubjectsCatalog.lessons.size.coerceAtLeast(1)
    val avgAccuracy = if (quizResults.isEmpty()) 0 else quizResults.map { it.percentage }.average().toInt()
    val doneHomework = homework.count { it.completed }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { ToolTopHeader(title = "Статистика успеваемости", onBack = onBack) }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryMetricCard(
                    modifier = Modifier.weight(1f),
                    title = "Баллы",
                    value = "${profile?.totalPoints ?: 0}",
                    accent = SunnyAmber
                )
                SummaryMetricCard(
                    modifier = Modifier.weight(1f),
                    title = "Точность тестов",
                    value = "$avgAccuracy%",
                    accent = EmeraldGreen
                )
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryMetricCard(
                    modifier = Modifier.weight(1f),
                    title = "Уроков пройдено",
                    value = "$completedLessons / $totalLessons",
                    accent = SkyBluePrimary
                )
                SummaryMetricCard(
                    modifier = Modifier.weight(1f),
                    title = "ДЗ выполнено",
                    value = "$doneHomework / ${homework.size}",
                    accent = VioletSecondary
                )
            }
        }
        item {
            Text("Прогресс по всем 12 предметам", style = MaterialTheme.typography.titleLarge)
        }
        items(SubjectsCatalog.subjects, key = { it.id }) { subject ->
            val subLessons = SubjectsCatalog.lessonsForSubject(subject.id)
            val done = subLessons.count { l -> lessonProgress.any { it.lessonId == l.id && it.completed } }
            val fraction = if (subLessons.isEmpty()) 0f else done.toFloat() / subLessons.size.toFloat()
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(subject.title, style = MaterialTheme.typography.titleMedium)
                        Text("$done/${subLessons.size} уроков", style = MaterialTheme.typography.labelMedium)
                    }
                    LinearProgressIndicator(
                        progress = { fraction },
                        color = subject.accentColor,
                        trackColor = subject.accentColor.copy(alpha = 0.16f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryMetricCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    accent: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, color = accent, fontWeight = FontWeight.ExtraBold)
        }
    }
}
