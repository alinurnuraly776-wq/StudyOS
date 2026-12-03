package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.curriculum.QuestionBank
import com.example.data.curriculum.SubjectsCatalog
import com.example.data.model.HomeworkTask
import com.example.data.model.LessonProgress
import com.example.data.model.QuizResultRecord
import com.example.data.model.UserProfile
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.OrangeTertiary
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.VioletSecondary

@Composable
fun HomeScreen(
    profile: UserProfile?,
    lessonProgress: List<LessonProgress>,
    quizResults: List<QuizResultRecord>,
    homework: List<HomeworkTask>,
    onSelectGrade: (Int) -> Unit,
    onOpenStudy: () -> Unit,
    onOpenAlgebra: () -> Unit,
    onOpenQuizCenter: () -> Unit,
    onOpenLesson: (subjectId: String, lessonId: String) -> Unit,
    onOpenTool: (String) -> Unit,
    onOpenAiTutor: () -> Unit
) {
    val selectedGrade = profile?.selectedGrade ?: 8
    val completedLessons = lessonProgress.count { it.completed }
    val totalLessons = SubjectsCatalog.lessons.size
    val resumeLesson = SubjectsCatalog.findLesson(profile?.lastLessonId) ?: SubjectsCatalog.lessons.first()
    val pendingHomework = homework.count { !it.completed }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner Card
        item {
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_study),
                            contentDescription = "Иллюстрация обучения StudyOS",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color(0xCC0D234D))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(18.dp)
                        ) {
                            Surface(
                                color = SunnyAmber,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = null,
                                        tint = Color(0xFF3E2200),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${profile?.totalPoints ?: 0} баллов • $selectedGrade класс",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF3E2200)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Привет, ${profile?.displayName ?: "Ученик"}!",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Text(
                                text = "Платформа StudyOS готова к новым победам",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }

                    // Resume Last Lesson Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (profile?.lastLessonId != null) "Продолжить с последнего урока" else "Рекомендуемый урок",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = resumeLesson.title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Button(
                            onClick = { onOpenLesson(resumeLesson.subjectId, resumeLesson.id) },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SkyBluePrimary),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("resume_lesson_button")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Открыть")
                        }
                    }
                }
            }
        }

        // Grade Selector Pills
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Твой класс",
                    style = MaterialTheme.typography.titleMedium
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items((1..11).toList()) { grade ->
                        FilterChip(
                            selected = grade == selectedGrade,
                            onClick = { onSelectGrade(grade) },
                            label = { Text("$grade класс") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SkyBluePrimary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("home_grade_chip_$grade")
                        )
                    }
                }
            }
        }

        // Key Stats Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatPillCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.School,
                    color = SkyBluePrimary,
                    value = "$completedLessons/$totalLessons",
                    label = "Уроков"
                )
                StatPillCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.EmojiEvents,
                    color = EmeraldGreen,
                    value = "${quizResults.size}",
                    label = "Тестов"
                )
                StatPillCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Description,
                    color = OrangeTertiary,
                    value = "$pendingHomework",
                    label = "Домашка"
                )
            }
        }

        // Big Colorful Feature Action Cards
        item {
            Text(
                text = "Главные разделы",
                style = MaterialTheme.typography.titleLarge
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BigLaunchCard(
                    modifier = Modifier.weight(1f),
                    title = "Учёба",
                    subtitle = "12 предметов и уроки",
                    icon = Icons.Filled.MenuBook,
                    gradientColors = listOf(Color(0xFF1D63ED), Color(0xFF0EA5E9)),
                    testTag = "home_card_study",
                    onClick = onOpenStudy
                )
                BigLaunchCard(
                    modifier = Modifier.weight(1f),
                    title = "Алгебра",
                    subtitle = "До 200 задач / урок",
                    icon = Icons.Filled.Functions,
                    gradientColors = listOf(Color(0xFF7C3AED), Color(0xFF6366F1)),
                    testTag = "home_card_algebra",
                    onClick = onOpenAlgebra
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BigLaunchCard(
                    modifier = Modifier.weight(1f),
                    title = "Тесты (${QuestionBank.curatedCount}+)",
                    subtitle = "Проверка знаний",
                    icon = Icons.Filled.Quiz,
                    gradientColors = listOf(Color(0xFFF97316), Color(0xFFF59E0B)),
                    testTag = "home_card_quiz",
                    onClick = onOpenQuizCenter
                )
                BigLaunchCard(
                    modifier = Modifier.weight(1f),
                    title = "ИИ-Помощник",
                    subtitle = "Объяснит любую тему",
                    icon = Icons.Filled.AutoAwesome,
                    gradientColors = listOf(Color(0xFF10B981), Color(0xFF06B6D4)),
                    testTag = "home_card_ai",
                    onClick = onOpenAiTutor
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickMiniToolButton(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Calculate,
                    title = "Калькулятор",
                    color = SkyBluePrimary,
                    onClick = { onOpenTool("calculator") }
                )
                QuickMiniToolButton(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Description,
                    title = "Заметки",
                    color = VioletSecondary,
                    onClick = { onOpenTool("notes") }
                )
                QuickMiniToolButton(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Build,
                    title = "Все инструменты",
                    color = OrangeTertiary,
                    onClick = { onOpenTool("hub") }
                )
            }
        }

        // Subject Progress Highlights
        item {
            Text(
                text = "Прогресс по предметам",
                style = MaterialTheme.typography.titleLarge
            )
        }

        items(SubjectsCatalog.subjects.take(6)) { subject ->
            val subLessons = SubjectsCatalog.lessonsForSubject(subject.id)
            val doneCount = subLessons.count { l -> lessonProgress.any { it.lessonId == l.id && it.completed } }
            val progressFraction = if (subLessons.isEmpty()) 0f else doneCount.toFloat() / subLessons.size
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (subject.id == "algebra") onOpenAlgebra() else onOpenStudy()
                    }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(subject.accentColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = subject.title.take(2).uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = subject.accentColor
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(subject.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "$doneCount/${subLessons.size} ур.",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { progressFraction },
                            color = subject.accentColor,
                            trackColor = subject.accentColor.copy(alpha = 0.15f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun StatPillCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    color: Color,
    value: String,
    label: String
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun BigLaunchCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(132.dp)
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(gradientColors))
                .padding(16.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.25f),
                modifier = Modifier
                    .size(64.dp)
                    .align(Alignment.BottomEnd)
            )
            Column(
                modifier = Modifier.align(Alignment.TopStart)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.9f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun QuickMiniToolButton(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(84.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = title, tint = color, modifier = Modifier.size(26.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
