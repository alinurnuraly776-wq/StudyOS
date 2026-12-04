package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.FlashcardsAndFormulasCatalog
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OrangeTertiary
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.VioletSecondary
import kotlin.math.sqrt

@Composable
fun FlashcardsTool(onBack: () -> Unit) {
    val allCards = FlashcardsAndFormulasCatalog.flashcards
    val subjects = remember { listOf("Все") + allCards.map { it.subjectTitle }.distinct() }
    var selectedSubject by remember { mutableStateOf("Все") }
    val cards = remember(selectedSubject) {
        if (selectedSubject == "Все") allCards else allCards.filter { it.subjectTitle == selectedSubject }
    }
    var cardIndex by remember(selectedSubject) { mutableIntStateOf(0) }
    var isFlipped by remember(selectedSubject, cardIndex) { mutableStateOf(false) }
    var knownCount by remember { mutableIntStateOf(0) }

    val activeCard = cards.getOrNull(cardIndex.coerceIn(0, (cards.size - 1).coerceAtLeast(0)))

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { ToolTopHeader(title = "Флеш-карточки для памяти", onBack = onBack) }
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
        if (activeCard != null) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Карточка ${cardIndex + 1} из ${cards.size}", style = MaterialTheme.typography.labelLarge)
                    Text("Выучено: $knownCount", style = MaterialTheme.typography.labelLarge, color = EmeraldGreen)
                }
            }
            item {
                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isFlipped) EmeraldGreen.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp)
                        .clickable { isFlipped = !isFlipped }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            color = (if (isFlipped) EmeraldGreen else SkyBluePrimary).copy(alpha = 0.16f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = if (isFlipped) "${activeCard.subjectTitle} • ОТВЕТ" else "${activeCard.subjectTitle} • ВОПРОС",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isFlipped) EmeraldGreen else SkyBluePrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        AnimatedContent(targetState = isFlipped, label = "flashcard_flip") { flipped ->
                            Text(
                                text = if (flipped) activeCard.back else activeCard.front,
                                style = MaterialTheme.typography.titleLarge,
                                textAlign = TextAlign.Center
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.Flip, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Нажми на карточку, чтобы перевернуть", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { cardIndex = (cardIndex + 1) % cards.size },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Повторить")
                    }
                    Button(
                        onClick = {
                            knownCount++
                            cardIndex = (cardIndex + 1) % cards.size
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Знаю!")
                    }
                }
            }
        }
    }
}

@Composable
fun FormulasSheetTool(onBack: () -> Unit) {
    var query by remember { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf("Все") }
    val items = FlashcardsAndFormulasCatalog.formulas
    val subjects = remember { listOf("Все") + items.map { it.subjectTitle }.distinct() }

    val filtered = remember(query, selectedSubject) {
        val q = query.trim().lowercase()
        items.filter {
            (selectedSubject == "Все" || it.subjectTitle == selectedSubject) &&
                (q.isEmpty() || it.title.lowercase().contains(q) || it.formula.lowercase().contains(q) || it.note.lowercase().contains(q))
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { ToolTopHeader(title = "Сборник формул и шпаргалки", onBack = onBack) }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Поиск формулы или правила") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(subjects) { s ->
                    FilterChip(selected = s == selectedSubject, onClick = { selectedSubject = s }, label = { Text(s) })
                }
            }
        }
        items(filtered, key = { it.id }) { item ->
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(color = VioletSecondary.copy(alpha = 0.14f), shape = RoundedCornerShape(8.dp)) {
                        Text(
                            item.subjectTitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = VioletSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = item.formula,
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = SkyBluePrimary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Text(item.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

private enum class StudyBotType(val title: String) {
    QUADRATIC("Бот: ax²+bx+c=0"),
    LINEAR("Бот: ax+b=c"),
    RADIX("Бот: 2/10/16 СС"),
    ELEMENTS("Бот: Химия (атомы)")
}

private data class ElementInfo(val z: Int, val symbol: String, val nameRu: String, val mass: String, val valence: String)

private val PERIODIC_QUICK = listOf(
    ElementInfo(1, "H", "Водород", "1.008", "I"),
    ElementInfo(2, "He", "Гелий", "4.003", "0"),
    ElementInfo(6, "C", "Углерод", "12.011", "II, IV"),
    ElementInfo(7, "N", "Азот", "14.007", "III, V"),
    ElementInfo(8, "O", "Кислород", "15.999", "II"),
    ElementInfo(11, "Na", "Натрий", "22.990", "I"),
    ElementInfo(12, "Mg", "Магний", "24.305", "II"),
    ElementInfo(13, "Al", "Алюминий", "26.982", "III"),
    ElementInfo(16, "S", "Сера", "32.06", "II, IV, VI"),
    ElementInfo(17, "Cl", "Хлор", "35.45", "I, III, V, VII"),
    ElementInfo(20, "Ca", "Кальций", "40.078", "II"),
    ElementInfo(26, "Fe", "Железо", "55.845", "II, III"),
    ElementInfo(29, "Cu", "Медь", "63.546", "I, II"),
    ElementInfo(47, "Ag", "Серебро", "107.87", "I"),
    ElementInfo(79, "Au", "Золото", "196.97", "I, III")
)

@Composable
fun OfflineStudyBotsTool(onBack: () -> Unit) {
    var activeBot by remember { mutableStateOf(StudyBotType.QUADRATIC) }

    // Quadratic bot state
    var qa by remember { mutableStateOf("1") }
    var qb by remember { mutableStateOf("-5") }
    var qc by remember { mutableStateOf("6") }

    // Linear bot state
    var la by remember { mutableStateOf("3") }
    var lb by remember { mutableStateOf("-7") }
    var lc by remember { mutableStateOf("11") }

    // Radix bot state
    var decInput by remember { mutableStateOf("42") }

    // Chem bot state
    var chemQuery by remember { mutableStateOf("Fe") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { ToolTopHeader(title = "Боты-помощники (без ИИ, офлайн)", onBack = onBack) }
        item {
            Text(
                "Быстрые алгоритмические боты работают мгновенно и без интернета: пошагово решают уравнения, переводят числа и подсказывают химию.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(StudyBotType.entries) { bot ->
                    FilterChip(
                        selected = bot == activeBot,
                        onClick = { activeBot = bot },
                        label = { Text(bot.title) }
                    )
                }
            }
        }

        when (activeBot) {
            StudyBotType.QUADRATIC -> item {
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Пошаговый бот: ax² + bx + c = 0", style = MaterialTheme.typography.titleMedium, color = SkyBluePrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(qa, { qa = it }, label = { Text("a") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                            OutlinedTextField(qb, { qb = it }, label = { Text("b") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                            OutlinedTextField(qc, { qc = it }, label = { Text("c") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        }
                        val a = qa.replace(",", ".").toDoubleOrNull()
                        val b = qb.replace(",", ".").toDoubleOrNull()
                        val c = qc.replace(",", ".").toDoubleOrNull()
                        val stepsText = if (a == null || b == null || c == null) {
                            "Введите числа для коэффициентов a, b, c."
                        } else if (a == 0.0) {
                            if (b == 0.0) "При a=0 и b=0 уравнение вырождено."
                            else "При a=0 это линейное уравнение ${b}x + $c = 0 ⇒ x = ${-c / b}"
                        } else {
                            val d = b * b - 4 * a * c
                            buildString {
                                appendLine("1) Дискриминант: D = b² - 4ac = ($b)² - 4·($a)·($c) = $d")
                                when {
                                    d > 0 -> {
                                        val s = sqrt(d)
                                        val x1 = (-b - s) / (2 * a)
                                        val x2 = (-b + s) / (2 * a)
                                        appendLine("2) D > 0 ⇒ два корня (√D ≈ ${String.format("%.4f", s)}):")
                                        appendLine("   x₁ = ${String.format("%.4f", x1)}")
                                        appendLine("   x₂ = ${String.format("%.4f", x2)}")
                                        append("3) Проверка Виета: x₁+x₂ = ${String.format("%.2f", x1 + x2)}, x₁·x₂ = ${String.format("%.2f", x1 * x2)}")
                                    }
                                    d == 0.0 -> {
                                        val x = -b / (2 * a)
                                        append("2) D = 0 ⇒ один корень: x = -b/(2a) = $x")
                                    }
                                    else -> append("2) D < 0 ⇒ действительных корней нет.")
                                }
                            }
                        }
                        BotOutputBox(stepsText)
                    }
                }
            }

            StudyBotType.LINEAR -> item {
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Пошаговый бот: ax + b = c", style = MaterialTheme.typography.titleMedium, color = VioletSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(la, { la = it }, label = { Text("a") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                            OutlinedTextField(lb, { lb = it }, label = { Text("b") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                            OutlinedTextField(lc, { lc = it }, label = { Text("c") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        }
                        val a = la.replace(",", ".").toDoubleOrNull()
                        val b = lb.replace(",", ".").toDoubleOrNull()
                        val c = lc.replace(",", ".").toDoubleOrNull()
                        val text = if (a == null || b == null || c == null) {
                            "Введите числа a, b, c."
                        } else if (a == 0.0) {
                            if (b == c) "Бесконечно много решений (любое x)." else "Решений нет."
                        } else {
                            val rhs = c - b
                            val x = rhs / a
                            "1) Переносим $b вправо: ${a}x = $c - ($b) = $rhs\n2) Делим на $a: x = $rhs / $a = ${String.format("%.4f", x).trimEnd('0').trimEnd('.')}"
                        }
                        BotOutputBox(text)
                    }
                }
            }

            StudyBotType.RADIX -> item {
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Бот систем счисления (Информатика)", style = MaterialTheme.typography.titleMedium, color = EmeraldGreen)
                        OutlinedTextField(
                            value = decInput,
                            onValueChange = { decInput = it.filter { ch -> ch.isDigit() }.take(8) },
                            label = { Text("Десятичное целое число (0..99999999)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        val n = decInput.toIntOrNull()
                        val output = if (n == null) {
                            "Введите целое положительное число."
                        } else {
                            val steps = mutableListOf<String>()
                            var cur = n
                            if (cur == 0) steps.add("0 : 2 = 0 (остаток 0)")
                            while (cur > 0) {
                                steps.add("$cur : 2 = ${cur / 2} (остаток ${cur % 2})")
                                cur /= 2
                            }
                            buildString {
                                appendLine("Двоичная (2): ${n.toString(2)}")
                                appendLine("Восьмеричная (8): ${n.toString(8)}")
                                appendLine("Шестнадцатеричная (16): ${n.toString(16).uppercase()}")
                                appendLine("Шаги деления на 2 (снизу вверх):")
                                append(steps.joinToString("\n"))
                            }
                        }
                        BotOutputBox(output)
                    }
                }
            }

            StudyBotType.ELEMENTS -> item {
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Химический бот-справочник", style = MaterialTheme.typography.titleMedium, color = OrangeTertiary)
                        OutlinedTextField(
                            value = chemQuery,
                            onValueChange = { chemQuery = it },
                            label = { Text("Символ, название или номер (напр.: Fe, Кислород, 6)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        val q = chemQuery.trim().lowercase()
                        val matches = PERIODIC_QUICK.filter {
                            q.isEmpty() || it.symbol.lowercase().contains(q) || it.nameRu.lowercase().contains(q) || it.z.toString() == q
                        }
                        val msg = if (matches.isEmpty()) {
                            "Элемент не найден в быстром справочнике. Попробуйте: H, C, N, O, Na, Mg, Al, S, Cl, Ca, Fe, Cu, Ag, Au."
                        } else {
                            matches.joinToString("\n\n") { el ->
                                "${el.symbol} — ${el.nameRu} (№ ${el.z})\n• Протонов и электронов: ${el.z}\n• Атомная масса Ar: ${el.mass}\n• Валентность: ${el.valence}"
                            }
                        }
                        BotOutputBox(msg)
                    }
                }
            }
        }
    }
}

@Composable
private fun BotOutputBox(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(14.dp)
        )
    }
}
