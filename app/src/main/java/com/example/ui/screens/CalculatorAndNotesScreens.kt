package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.SubjectsCatalog
import com.example.data.model.CalcHistoryEntry
import com.example.data.model.NoteColorKey
import com.example.data.model.StudyNote
import com.example.ui.theme.CoralRed
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LightOnSurface
import com.example.ui.theme.NoteAmberBg
import com.example.ui.theme.NoteCoralBg
import com.example.ui.theme.NoteEmeraldBg
import com.example.ui.theme.NoteIndigoBg
import com.example.ui.theme.NoteSkyBg
import com.example.ui.theme.NoteVioletBg
import com.example.ui.theme.OrangeTertiary
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.VioletSecondary
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun CalculatorScreen(
    expression: String,
    preview: String,
    error: String?,
    history: List<CalcHistoryEntry>,
    onBack: () -> Unit,
    onInput: (String) -> Unit,
    onSelectHistory: (String) -> Unit,
    onClearHistory: () -> Unit
) {
    val rows = listOf(
        listOf("C", "(", ")", "÷"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "−"),
        listOf("1", "2", "3", "+"),
        listOf("0", ".", "%", "=")
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                }
                Text("Умный калькулятор", style = MaterialTheme.typography.headlineSmall)
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = expression.ifBlank { "Введите выражение" },
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = if (expression.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.End,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = error ?: "= $preview",
                        style = MaterialTheme.typography.displaySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = if (error != null) CoralRed else SkyBluePrimary,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("calculator_preview")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = { onInput("DEL") },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("calc_backspace")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Удалить символ")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Стереть")
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        row.forEach { key ->
                            val bg = when (key) {
                                "=" -> EmeraldGreen
                                "C" -> CoralRed
                                "÷", "×", "−", "+" -> VioletSecondary
                                "(", ")", "%" -> OrangeTertiary
                                else -> MaterialTheme.colorScheme.surface
                            }
                            val fg = when (key) {
                                "=", "C", "÷", "×", "−", "+", "(", ")", "%" -> Color.White
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = bg,
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(60.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { onInput(key) }
                                    .testTag("calc_key_$key")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = key,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = fg
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.History, contentDescription = null, tint = SkyBluePrimary)
                    Text("История вычислений", style = MaterialTheme.typography.titleMedium)
                }
                if (history.isNotEmpty()) {
                    TextButton(
                        onClick = onClearHistory,
                        modifier = Modifier.testTag("clear_calc_history")
                    ) {
                        Icon(Icons.Filled.DeleteSweep, contentDescription = null, tint = CoralRed)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Очистить", color = CoralRed)
                    }
                }
            }
        }

        if (history.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "История пока пуста. Нажмите «=», чтобы сохранить вычисление.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            items(history, key = { it.id }) { item ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectHistory(item.expression) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.expression,
                            style = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "= ${item.result}",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = SkyBluePrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NotesScreen(
    notes: List<StudyNote>,
    onBack: () -> Unit,
    onSaveNote: (noteId: String?, title: String, content: String, subjectTag: String, colorKey: NoteColorKey, pinned: Boolean) -> Unit,
    onTogglePin: (noteId: String, pinned: Boolean) -> Unit,
    onDeleteNote: (noteId: String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var pinnedOnly by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<StudyNote?>(null) }
    var showEditor by remember { mutableStateOf(false) }

    val filteredNotes = remember(notes, searchQuery, pinnedOnly) {
        notes.filter { note ->
            val matchesPin = !pinnedOnly || note.pinned
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                note.title.lowercase().contains(q) ||
                note.content.lowercase().contains(q) ||
                note.subjectTag.lowercase().contains(q)
            matchesPin && matchesQuery
        }.sortedWith(compareByDescending<StudyNote> { it.pinned })
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingNote = null
                    showEditor = true
                },
                containerColor = VioletSecondary,
                contentColor = Color.White,
                modifier = Modifier.testTag("add_note_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Создать заметку")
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
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                    Column {
                        Text("Учебные заметки", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            "Конспекты, формулы и идеи по предметам",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Поиск по заметкам") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("notes_search_input")
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !pinnedOnly,
                        onClick = { pinnedOnly = false },
                        label = { Text("Все (${notes.size})") }
                    )
                    FilterChip(
                        selected = pinnedOnly,
                        onClick = { pinnedOnly = true },
                        label = { Text("Закреплённые (${notes.count { it.pinned }})") }
                    )
                }
            }

            if (filteredNotes.isEmpty()) {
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
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Заметок не найдено", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Нажмите «+», чтобы создать новую цветную карточку с конспектом.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(filteredNotes, key = { it.id }) { note ->
                    val bg = noteColorValue(NoteColorKey.fromRaw(note.colorKey))
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = bg),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                editingNote = note
                                showEditor = true
                            }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.72f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = note.subjectTag,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = LightOnSurface,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Row {
                                    IconButton(
                                        onClick = { onTogglePin(note.id, !note.pinned) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (note.pinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                                            contentDescription = if (note.pinned) "Открепить" else "Закрепить",
                                            tint = if (note.pinned) OrangeTertiary else LightOnSurface.copy(alpha = 0.65f)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            editingNote = note
                                            showEditor = true
                                        },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Edit,
                                            contentDescription = "Редактировать",
                                            tint = LightOnSurface.copy(alpha = 0.75f)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteNote(note.id) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = "Удалить заметку",
                                            tint = CoralRed
                                        )
                                    }
                                }
                            }
                            Text(
                                text = note.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = LightOnSurface
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = note.content,
                                style = MaterialTheme.typography.bodyMedium,
                                color = LightOnSurface.copy(alpha = 0.85f)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Создано: ${formatNoteTimestamp(note.createdAt)} • Изменено: ${formatNoteTimestamp(note.updatedAt)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = LightOnSurface.copy(alpha = 0.62f)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        NoteEditorDialog(
            initial = editingNote,
            onDismiss = { showEditor = false },
            onSave = { title, content, tag, colorKey, pinned ->
                onSaveNote(editingNote?.id, title, content, tag, colorKey, pinned)
                showEditor = false
            }
        )
    }
}

@Composable
private fun NoteEditorDialog(
    initial: StudyNote?,
    onDismiss: () -> Unit,
    onSave: (title: String, content: String, subjectTag: String, colorKey: NoteColorKey, pinned: Boolean) -> Unit
) {
    var title by remember(initial) { mutableStateOf(initial?.title.orEmpty()) }
    var content by remember(initial) { mutableStateOf(initial?.content.orEmpty()) }
    var subjectTag by remember(initial) { mutableStateOf(initial?.subjectTag ?: "Общее") }
    var colorKey by remember(initial) { mutableStateOf(NoteColorKey.fromRaw(initial?.colorKey)) }
    var pinned by remember(initial) { mutableStateOf(initial?.pinned == true) }

    val tags = remember { listOf("Общее") + SubjectsCatalog.subjects.map { it.title } }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Новая заметка" else "Редактировать заметку") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Заголовок") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Текст заметки") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Предмет", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(tags) { tag ->
                        FilterChip(
                            selected = tag == subjectTag,
                            onClick = { subjectTag = tag },
                            label = { Text(tag) }
                        )
                    }
                }
                Text("Цвет карточки", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NoteColorKey.entries.forEach { key ->
                        val selected = key == colorKey
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(noteColorValue(key))
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) SkyBluePrimary else Color.Gray.copy(alpha = 0.4f),
                                    shape = CircleShape
                                )
                                .clickable { colorKey = key }
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { pinned = !pinned }
                ) {
                    Icon(
                        imageVector = if (pinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                        contentDescription = null,
                        tint = if (pinned) OrangeTertiary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (pinned) "Закреплена вверху" else "Закрепить заметку")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, content, subjectTag, colorKey, pinned) },
                enabled = title.isNotBlank() || content.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = SkyBluePrimary)
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}

private fun noteColorValue(key: NoteColorKey): Color = when (key) {
    NoteColorKey.SKY -> NoteSkyBg
    NoteColorKey.VIOLET -> NoteVioletBg
    NoteColorKey.AMBER -> NoteAmberBg
    NoteColorKey.EMERALD -> NoteEmeraldBg
    NoteColorKey.CORAL -> NoteCoralBg
    NoteColorKey.INDIGO -> NoteIndigoBg
}

private fun formatNoteTimestamp(ts: Timestamp?): String {
    val date = ts?.toDate() ?: return "только что"
    val fmt = SimpleDateFormat("dd.MM.yy HH:mm", Locale.getDefault())
    return fmt.format(date)
}
