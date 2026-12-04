package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.curriculum.AlgebraTopic
import com.example.data.curriculum.QuestionBank
import com.example.data.curriculum.SubjectsCatalog
import com.example.data.model.QuizDifficulty
import com.example.data.model.QuizResultRecord
import com.example.ui.ActiveQuizSession
import com.example.ui.theme.CoralRed
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.OrangeTertiary
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.VioletSecondary

@Composable
fun QuizCenterScreen(
    selectedGrade: Int,
    activeSession: ActiveQuizSession?,
    quizResults: List<QuizResultRecord>,
    onStartQuiz: (subjectId: String, lessonId: String?, title: String, difficulty: QuizDifficulty, grade: Int, count: Int) -> Unit,
    onStartAlgebraTopic: (AlgebraTopic, Int) -> Unit,
    onSelectOption: (Int) -> Unit,
    onCheckAnswer: () -> Unit,
    onNextQuestion: () -> Unit,
    onRestartQuiz: () -> Unit,
    onCloseQuiz: () -> Unit
) {
    if (activeSession != null) {
        ActiveQuizScreen(
            session = activeSession,
            onSelectOption = onSelectOption,
            onCheckAnswer = onCheckAnswer,
            onNextQuestion = onNextQuestion,
            onRestart = onRestartQuiz,
            onClose = onCloseQuiz
        )
        return
    }

    var pickedSubject by remember { mutableStateOf("all") }
    var pickedDifficulty by remember { mutableStateOf(QuizDifficulty.MEDIUM) }
    var pickedCount by remember { mutableIntStateOf(10) }
    var useAllGrades by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Библиотека тестов", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Готовых авторских вопросов в базе: ${QuestionBank.curatedCount}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Плюс генератор по 8 урокам алгебры: до 200 уникальных заданий на урок (${QuestionBank.algebraGeneratedTotalCount} всего). Порядок случайный, без повторов.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        // Quick test modes
        item {
            Text("Дополнительные режимы", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    QuickModeCard(
                        title = "Блиц-марафон",
                        subtitle = "20 случайных вопросов",
                        accent = OrangeTertiary,
                        onClick = {
                            onStartQuiz("all", null, "Блиц-марафон • Все предметы", QuizDifficulty.EASY, 0, 20)
                        }
                    )
                }
                item {
                    QuickModeCard(
                        title = "Экзамен ЕНТ / ОГЭ",
                        subtitle = "30 заданий (средний)",
                        accent = SkyBluePrimary,
                        onClick = {
                            onStartQuiz("all", null, "Экзамен ЕНТ / ОГЭ", QuizDifficulty.MEDIUM, 0, 30)
                        }
                    )
                }
                item {
                    QuickModeCard(
                        title = "Олимпиадный вызов",
                        subtitle = "15 сложных задач",
                        accent = VioletSecondary,
                        onClick = {
                            onStartQuiz("all", null, "Олимпиадный вызов", QuizDifficulty.HARD, 0, 15)
                        }
                    )
                }
                item {
                    QuickModeCard(
                        title = "Алгебра-микс 50",
                        subtitle = "50 уникальных примеров",
                        accent = EmeraldGreen,
                        onClick = {
                            onStartQuiz("algebra", null, "Алгебра-микс • 50 задач", QuizDifficulty.MEDIUM, 0, 50)
                        }
                    )
                }
            }
        }

        // Subject selector
        item {
            Text("1. Выбери предмет", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = pickedSubject == "all",
                        onClick = { pickedSubject = "all" },
                        label = { Text("Все 12 предметов") }
                    )
                }
                items(SubjectsCatalog.subjects) { s ->
                    FilterChip(
                        selected = pickedSubject == s.id,
                        onClick = { pickedSubject = s.id },
                        label = { Text("${s.shortTitle} (${QuestionBank.countForSubject(s.id)})") }
                    )
                }
            }
        }

        // Difficulty & Grade
        item {
            Text("2. Сложность и класс", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(QuizDifficulty.entries) { diff ->
                    FilterChip(
                        selected = pickedDifficulty == diff,
                        onClick = { pickedDifficulty = diff },
                        label = { Text(diff.labelRu) }
                    )
                }
                item {
                    FilterChip(
                        selected = !useAllGrades,
                        onClick = { useAllGrades = !useAllGrades },
                        label = { Text(if (useAllGrades) "Все классы" else "$selectedGrade класс") }
                    )
                }
            }
        }

        // Question count
        item {
            Text("3. Количество вопросов", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            val counts = if (pickedSubject == "algebra" || pickedSubject == "all") listOf(5, 10, 20, 40, 100, 200) else listOf(5, 10, 20, 40)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(counts) { c ->
                    FilterChip(
                        selected = pickedCount == c,
                        onClick = { pickedCount = c },
                        label = { Text("$c вопр.") }
                    )
                }
            }
        }

        item {
            val subjectName = if (pickedSubject == "all") "Смешанный марафон" else SubjectsCatalog.findSubject(pickedSubject).title
            Button(
                onClick = {
                    onStartQuiz(
                        pickedSubject,
                        null,
                        "$subjectName • ${pickedDifficulty.labelRu}",
                        pickedDifficulty,
                        if (useAllGrades) 0 else selectedGrade,
                        pickedCount
                    )
                },
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SkyBluePrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("start_quiz_button")
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Начать тест ($pickedCount вопросов)", style = MaterialTheme.typography.titleMedium)
            }
        }

        // Dedicated Algebra 200-question per topic launcher
        item {
            Text("Алгебра: до 200 заданий по теме", style = MaterialTheme.typography.titleLarge)
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(AlgebraTopic.entries) { topic ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .width(210.dp)
                            .clickable { onStartAlgebraTopic(topic, 50) }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(topic.titleRu, style = MaterialTheme.typography.titleSmall, minLines = 2)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = { onStartAlgebraTopic(topic, 25) },
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    modifier = Modifier.height(36.dp)
                                ) { Text("25") }
                                Button(
                                    onClick = { onStartAlgebraTopic(topic, 200) },
                                    colors = ButtonDefaults.buttonColors(containerColor = VioletSecondary),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    modifier = Modifier.height(36.dp)
                                ) { Text("200") }
                            }
                        }
                    }
                }
            }
        }

        // Result History
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.History, contentDescription = null, tint = SkyBluePrimary)
                Text("История результатов (${quizResults.size})", style = MaterialTheme.typography.titleLarge)
            }
        }

        if (quizResults.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Пока нет пройденных тестов. Запусти свой первый тест выше!",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(quizResults, key = { it.id }) { res ->
                val pct = res.percentage.toInt()
                val badgeColor = when {
                    pct >= 80 -> EmeraldGreen
                    pct >= 50 -> OrangeTertiary
                    else -> CoralRed
                }
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(res.subjectTitle, style = MaterialTheme.typography.labelMedium, color = SkyBluePrimary)
                            Text(res.topicTitle, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Правильно: ${res.score} из ${res.totalQuestions} • +${res.pointsEarned} баллов",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = badgeColor.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                "$pct%",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = badgeColor,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveQuizScreen(
    session: ActiveQuizSession,
    onSelectOption: (Int) -> Unit,
    onCheckAnswer: () -> Unit,
    onNextQuestion: () -> Unit,
    onRestart: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    if (session.isFinished) {
        val total = session.questions.size.coerceAtLeast(1)
        val pct = ((session.correctCount.toDouble() / total) * 100).toInt()
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Image(
                    painter = painterResource(id = R.drawable.img_quiz_trophy),
                    contentDescription = "Результат теста",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(24.dp))
                )
            }
            item {
                Text("Тест завершён!", style = MaterialTheme.typography.displaySmall)
                Text(
                    "${session.subjectTitle} • ${session.topicTitle}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${session.correctCount}/$total", style = MaterialTheme.typography.headlineMedium, color = SkyBluePrimary)
                            Text("Верно", style = MaterialTheme.typography.bodySmall)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$pct%", style = MaterialTheme.typography.headlineMedium, color = EmeraldGreen)
                            Text("Точность", style = MaterialTheme.typography.bodySmall)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("+${session.pointsEarned}", style = MaterialTheme.typography.headlineMedium, color = OrangeTertiary)
                            Text("Баллов", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            item {
                Button(
                    onClick = onRestart,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SkyBluePrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Пройти заново (новый порядок)")
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onClose,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Icon(Icons.Filled.EmojiEvents, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("К списку тестов")
                }
            }
        }
        return
    }

    val q = session.questions[session.currentIndex]
    val progress = (session.currentIndex + 1).toFloat() / session.questions.size.coerceAtLeast(1)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(session.subjectTitle, style = MaterialTheme.typography.labelLarge, color = SkyBluePrimary)
                    Text(
                        "Вопрос ${session.currentIndex + 1} из ${session.questions.size}",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = "Выйти из теста")
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress },
                color = SkyBluePrimary,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
            )
        }

        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Surface(
                        color = VioletSecondary.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            "${q.difficulty.labelRu} • ${q.grade} класс",
                            style = MaterialTheme.typography.labelMedium,
                            color = VioletSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(q.prompt, style = MaterialTheme.typography.titleLarge)
                }
            }
        }

        items(q.options.indices.toList()) { idx ->
            val selected = session.selectedOptionIndex == idx
            val isCorrectOption = idx == q.correctIndex
            val cardBg = when {
                session.answerChecked && isCorrectOption -> EmeraldGreen.copy(alpha = 0.18f)
                session.answerChecked && selected && !isCorrectOption -> MaterialTheme.colorScheme.errorContainer
                selected -> SkyBluePrimary.copy(alpha = 0.16f)
                else -> MaterialTheme.colorScheme.surface
            }
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !session.answerChecked) { onSelectOption(idx) }
                    .testTag("quiz_option_$idx")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = if (selected) SkyBluePrimary else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${'A' + idx}",
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(q.options[idx], style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    if (session.answerChecked && isCorrectOption) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = "Верно", tint = EmeraldGreen)
                    }
                }
            }
        }

        if (session.answerChecked) {
            val isRight = session.selectedOptionIndex == q.correctIndex
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isRight) EmeraldGreen.copy(alpha = 0.15f) else MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (isRight) "Отлично! Правильный ответ" else "Неверно. Правильный ответ: ${q.options[q.correctIndex]}",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isRight) EmeraldGreen else MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(q.explanation, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        item {
            if (!session.answerChecked) {
                Button(
                    onClick = onCheckAnswer,
                    enabled = session.selectedOptionIndex != null,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SkyBluePrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("quiz_check_button")
                ) {
                    Text("Проверить ответ", style = MaterialTheme.typography.titleMedium)
                }
            } else {
                Button(
                    onClick = onNextQuestion,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("quiz_next_button")
                ) {
                    Text(
                        if (session.currentIndex + 1 < session.questions.size) "Следующий вопрос" else "Завершить и сохранить результат",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickModeCard(
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .width(196.dp)
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Surface(
                color = accent.copy(alpha = 0.16f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Режим",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
