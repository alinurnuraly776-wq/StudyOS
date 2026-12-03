package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.curriculum.AlgebraQuestionEngine
import com.example.data.curriculum.AlgebraTopic
import com.example.data.curriculum.LessonContent
import com.example.data.curriculum.QuestionBank
import com.example.data.curriculum.SubjectsCatalog
import com.example.data.model.LessonProgress
import com.example.data.model.QuizDifficulty
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OrangeTertiary
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.VioletSecondary

@Composable
fun StudyScreen(
    selectedGrade: Int,
    lastLessonId: String?,
    lessonProgress: List<LessonProgress>,
    onOpenAlgebraSpotlight: () -> Unit,
    onOpenLesson: (subjectId: String, lessonId: String) -> Unit,
    onStartSubjectQuiz: (subjectId: String, lessonId: String?, title: String) -> Unit
) {
    var filterGrade by remember { mutableStateOf<Int?>(null) }
    var expandedSubjectId by remember { mutableStateOf<String?>(null) }
    val resumeLesson = SubjectsCatalog.findLesson(lastLessonId)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Учёба по предметам", style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "Выбери предмет, тему и открой полный урок с теорией, разбором и практикой.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (resumeLesson != null) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Продолжить с последнего урока",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                resumeLesson.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { onOpenLesson(resumeLesson.subjectId, resumeLesson.id) },
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Text("Далее")
                        }
                    }
                }
            }
        }

        // Dedicated Algebra Spotlight Banner
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenAlgebraSpotlight)
                    .testTag("study_algebra_banner"),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_algebra_banner),
                        contentDescription = "Раздел Алгебры",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xD91E1B4B), Color(0x661E1B4B))
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Особый раздел: Алгебра",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Text(
                                "8 ключевых тем • Пошаговые разборы • До 200 уникальных заданий на урок",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Открыть Алгебру",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }

        // Grade Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = filterGrade == null,
                        onClick = { filterGrade = null },
                        label = { Text("Все классы") }
                    )
                }
                item {
                    FilterChip(
                        selected = filterGrade == selectedGrade,
                        onClick = { filterGrade = selectedGrade },
                        label = { Text("Мой ($selectedGrade кл.)") }
                    )
                }
                items((5..11).toList()) { g ->
                    if (g != selectedGrade) {
                        FilterChip(
                            selected = filterGrade == g,
                            onClick = { filterGrade = g },
                            label = { Text("$g кл.") }
                        )
                    }
                }
            }
        }

        val visibleSubjects = SubjectsCatalog.subjects.filter { subj ->
            filterGrade == null || filterGrade in subj.grades
        }

        items(visibleSubjects, key = { it.id }) { subject ->
            val subjectLessons = SubjectsCatalog.lessonsForSubject(subject.id)
            val completedCount = subjectLessons.count { l ->
                lessonProgress.any { it.lessonId == l.id && it.completed }
            }
            val qCount = QuestionBank.countForSubject(subject.id)
            val isExpanded = expandedSubjectId == subject.id

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (subject.id == "algebra") {
                            onOpenAlgebraSpotlight()
                        } else {
                            expandedSubjectId = if (isExpanded) null else subject.id
                        }
                    }
                    .testTag("subject_card_${subject.id}")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(subject.accentColor.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (subject.id == "algebra") Icons.Filled.Functions else Icons.Filled.MenuBook,
                                contentDescription = null,
                                tint = subject.accentColor,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(subject.title, style = MaterialTheme.typography.titleLarge)
                                Surface(
                                    color = subject.accentColor.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "${subject.grades.first()}–${subject.grades.last()} кл.",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = subject.accentColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = subject.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Пройдено уроков: $completedCount/${subjectLessons.size} • Вопросов: $qCount",
                                style = MaterialTheme.typography.labelMedium,
                                color = subject.accentColor
                            )
                        }
                    }

                    AnimatedVisibility(visible = isExpanded) {
                        Column(
                            modifier = Modifier.padding(top = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            subjectLessons.forEach { lesson ->
                                val isDone = lessonProgress.any { it.lessonId == lesson.id && it.completed }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenLesson(subject.id, lesson.id) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                "${lesson.grade} класс • ${lesson.durationMinutes} мин",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = subject.accentColor
                                            )
                                            Text(lesson.title, style = MaterialTheme.typography.titleSmall)
                                        }
                                        if (isDone) {
                                            Icon(
                                                Icons.Filled.CheckCircle,
                                                contentDescription = "Пройдено",
                                                tint = EmeraldGreen
                                            )
                                        } else {
                                            Icon(
                                                Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = "Открыть урок"
                                            )
                                        }
                                    }
                                }
                            }
                            OutlinedButton(
                                onClick = { onStartSubjectQuiz(subject.id, null, subject.title) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.Quiz, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Пройти тест по предмету «${subject.title}»")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AlgebraSpotlightScreen(
    lessonProgress: List<LessonProgress>,
    onBack: () -> Unit,
    onOpenLesson: (subjectId: String, lessonId: String) -> Unit,
    onStartAlgebraMarathon: (AlgebraTopic, Int) -> Unit
) {
    BackHandler(onBack = onBack)
    val algebraLessons = SubjectsCatalog.lessonsForSubject("algebra")
    val completedCount = algebraLessons.count { l -> lessonProgress.any { it.lessonId == l.id && it.completed } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                }
                Text("Раздел Алгебры", style = MaterialTheme.typography.headlineMedium)
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Image(
                        painter = painterResource(id = R.drawable.img_algebra_banner),
                        contentDescription = "Иллюстрация раздела Алгебры",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(155.dp)
                    )
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Полный курс школьной алгебры",
                            style = MaterialTheme.typography.titleLarge,
                            color = SkyBluePrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Уравнения, выражения, дроби, проценты, функции, степени и прогрессии. В каждом уроке — теория, пошаговый разбор и до ${AlgebraQuestionEngine.MAX_QUESTIONS_PER_LESSON} уникальных заданий!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Освоено тем: $completedCount из ${algebraLessons.size}", style = MaterialTheme.typography.labelLarge)
                            Text(
                                "${((completedCount.toFloat() / algebraLessons.size.coerceAtLeast(1)) * 100).toInt()}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldGreen
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { completedCount.toFloat() / algebraLessons.size.coerceAtLeast(1) },
                            color = VioletSecondary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                        )
                    }
                }
            }
        }

        items(algebraLessons, key = { it.id }) { lesson ->
            val prog = lessonProgress.firstOrNull { it.lessonId == lesson.id }
            val isDone = prog?.completed == true
            val topic = lesson.algebraTopic

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = VioletSecondary.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                "${lesson.grade} класс • ${lesson.durationMinutes} мин",
                                style = MaterialTheme.typography.labelMedium,
                                color = VioletSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        if (isDone) {
                            Surface(
                                color = EmeraldGreen.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    "Пройден • ${prog?.practiceScore ?: 100}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldGreen,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(lesson.title, style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        lesson.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onOpenLesson("algebra", lesson.id) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SkyBluePrimary),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Урок")
                        }
                        if (topic != null) {
                            OutlinedButton(
                                onClick = { onStartAlgebraMarathon(topic, 20) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("20 задач")
                            }
                            OutlinedButton(
                                onClick = { onStartAlgebraMarathon(topic, 200) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("200")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LessonDetailScreen(
    lesson: LessonContent,
    isCompleted: Boolean,
    onBack: () -> Unit,
    onMarkCompleted: (practiceScore: Int) -> Unit,
    onStartLessonQuiz: () -> Unit
) {
    BackHandler(onBack = onBack)
    val subject = SubjectsCatalog.findSubject(lesson.subjectId)
    val selectedAnswers = remember(lesson.id) { mutableStateMapOf<String, Int>() }
    val checkedTasks = remember(lesson.id) { mutableStateMapOf<String, Boolean>() }
    val shownHints = remember(lesson.id) { mutableStateMapOf<String, Boolean>() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "${subject.title} • ${lesson.grade} класс",
                        style = MaterialTheme.typography.labelLarge,
                        color = subject.accentColor
                    )
                    Text(lesson.title, style = MaterialTheme.typography.headlineSmall)
                }
            }
        }

        item {
            Surface(
                color = subject.accentColor.copy(alpha = 0.12f),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Filled.Timer, contentDescription = null, tint = subject.accentColor)
                    Text(
                        "${lesson.summary} (≈ ${lesson.durationMinutes} мин)",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        // Theory Cards
        items(lesson.theorySections) { (heading, body) ->
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(heading, style = MaterialTheme.typography.titleMedium, color = subject.accentColor)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(body, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        // Worked Step-by-Step Example
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(lesson.workedExampleTitle, style = MaterialTheme.typography.titleMedium, color = VioletSecondary)
                    Text(
                        lesson.workedExampleProblem,
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = JetBrainsMonoFontFamily
                    )
                    lesson.workedExampleSteps.forEach { step ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(step.title, style = MaterialTheme.typography.labelLarge, color = SkyBluePrimary)
                                Text(
                                    step.expression,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = JetBrainsMonoFontFamily
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    step.explanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Interactive Practice Exercises
        item {
            Text("Практические задания", style = MaterialTheme.typography.titleLarge)
        }

        items(lesson.practiceTasks, key = { it.id }) { task ->
            val picked = selectedAnswers[task.id]
            val isChecked = checkedTasks[task.id] == true
            val showHint = shownHints[task.id] == true

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(task.prompt, style = MaterialTheme.typography.titleMedium)

                    task.options.forEachIndexed { idx, opt ->
                        val bgColor = when {
                            isChecked && idx == task.correctIndex -> EmeraldGreen.copy(alpha = 0.18f)
                            isChecked && picked == idx && idx != task.correctIndex -> MaterialTheme.colorScheme.errorContainer
                            picked == idx -> SkyBluePrimary.copy(alpha = 0.16f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = bgColor,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !isChecked) { selectedAnswers[task.id] = idx }
                        ) {
                            Text(
                                text = "${'А' + idx}) $opt",
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { shownHints[task.id] = !showHint },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Filled.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Подсказка")
                        }
                        Button(
                            onClick = { checkedTasks[task.id] = true },
                            enabled = picked != null && !isChecked,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text(if (isChecked) "Проверено" else "Проверить")
                        }
                    }

                    if (showHint) {
                        Text(
                            text = "Подсказка: ${task.hint}",
                            style = MaterialTheme.typography.bodySmall,
                            color = OrangeTertiary
                        )
                    }

                    if (isChecked) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (picked == task.correctIndex) "Верно! Пошаговое решение:" else "Обрати внимание на решение:",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (picked == task.correctIndex) EmeraldGreen else MaterialTheme.colorScheme.error
                            )
                            task.solutionSteps.forEach { st ->
                                Text("• $st", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }

        // Complete Lesson & Quiz Buttons
        item {
            val totalPractice = lesson.practiceTasks.size.coerceAtLeast(1)
            val correctPractice = lesson.practiceTasks.count { t -> selectedAnswers[t.id] == t.correctIndex }
            val practicePct = ((correctPractice.toDouble() / totalPractice) * 100).toInt()

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { onMarkCompleted(if (checkedTasks.isEmpty()) 100 else practicePct) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isCompleted) EmeraldGreen else SkyBluePrimary
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("complete_lesson_button")
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isCompleted) "Урок уже пройден (обновить)" else "Завершить урок (+25 баллов)")
                }

                OutlinedButton(
                    onClick = onStartLessonQuiz,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Icon(Icons.Filled.Quiz, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (lesson.algebraTopic != null) "Тест по уроку (до 200 заданий)"
                        else "Пройти тест по теме урока"
                    )
                }
            }
        }
    }
}
