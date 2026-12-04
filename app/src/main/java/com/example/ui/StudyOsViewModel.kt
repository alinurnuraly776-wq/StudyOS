package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.CalculatorEngine
import com.example.data.curriculum.AlgebraQuestionEngine
import com.example.data.curriculum.AlgebraTopic
import com.example.data.curriculum.QuestionBank
import com.example.data.curriculum.QuizQuestion
import com.example.data.curriculum.SubjectsCatalog
import com.example.data.model.CalcHistoryEntry
import com.example.data.model.HomeworkTask
import com.example.data.model.LessonProgress
import com.example.data.model.NoteColorKey
import com.example.data.model.QuizDifficulty
import com.example.data.model.QuizResultRecord
import com.example.data.model.StudyNote
import com.example.data.model.TaskPriority
import com.example.data.model.UserProfile
import com.example.data.repository.AiTutorRepository
import com.example.data.repository.StudyDataRepository
import com.example.data.repository.TutorChatTurn
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class ActiveQuizSession(
    val subjectId: String,
    val subjectTitle: String,
    val topicTitle: String,
    val difficulty: QuizDifficulty,
    val grade: Int,
    val questions: List<QuizQuestion>,
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val answerChecked: Boolean = false,
    val correctCount: Int = 0,
    val isFinished: Boolean = false,
    val pointsEarned: Int = 0
)

data class StudyTimerState(
    val presetMinutes: Int = 25,
    val remainingSeconds: Int = 25 * 60,
    val isRunning: Boolean = false
)

sealed interface AiConnectionState {
    data object Checking : AiConnectionState
    data class Connected(val info: String) : AiConnectionState
    data class Disconnected(val reason: String) : AiConnectionState
}

class StudyOsViewModel(
    private val repository: StudyDataRepository,
    private val aiRepository: AiTutorRepository,
    private val currentUserId: String,
    defaultDisplayName: String
) : ViewModel() {

    private companion object {
        const val TAG = "StudyOsVM"
        const val STOP_TIMEOUT_MS = 5000L
    }

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(currentUserId, defaultDisplayName)
        }
        checkAiHealth()
    }

    private fun <T> kotlinx.coroutines.flow.Flow<T>.toUiStateFlow(
        initial: UiState<T> = UiState.Loading,
        errorLabel: String
    ): StateFlow<UiState<T>> = this
        .map<T, UiState<T>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, errorLabel, root)
            emit(UiState.Error(root.message ?: errorLabel))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = initial
        )

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeProfile(currentUserId)
            .toUiStateFlow(errorLabel = "Не удалось загрузить профиль")

    val lessonProgressState: StateFlow<UiState<List<LessonProgress>>> =
        repository.observeLessonProgress(currentUserId)
            .toUiStateFlow(errorLabel = "Не удалось загрузить прогресс уроков")

    val quizResultsState: StateFlow<UiState<List<QuizResultRecord>>> =
        repository.observeQuizResults(currentUserId)
            .toUiStateFlow(errorLabel = "Не удалось загрузить историю тестов")

    val notesState: StateFlow<UiState<List<StudyNote>>> =
        repository.observeNotes(currentUserId)
            .toUiStateFlow(errorLabel = "Не удалось загрузить заметки")

    val homeworkState: StateFlow<UiState<List<HomeworkTask>>> =
        repository.observeHomework(currentUserId)
            .toUiStateFlow(errorLabel = "Не удалось загрузить домашние задания")

    val calcHistoryState: StateFlow<UiState<List<CalcHistoryEntry>>> =
        repository.observeCalcHistory(currentUserId)
            .toUiStateFlow(errorLabel = "Не удалось загрузить историю калькулятора")

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    // --- Profile & Settings ---
    fun setSelectedGrade(grade: Int) {
        viewModelScope.launch {
            repository.updateGradeAndPreferences(currentUserId, selectedGrade = grade)
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Не удалось сохранить класс" }
        }
    }

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateGradeAndPreferences(currentUserId, darkModeEnabled = enabled)
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Ошибка сохранения темы" }
        }
    }

    fun openLesson(subjectId: String, lessonId: String) {
        viewModelScope.launch {
            repository.recordLastOpenedLesson(currentUserId, subjectId, lessonId)
        }
    }

    fun completeLesson(lessonId: String, subjectId: String, practiceScore: Int) {
        viewModelScope.launch {
            repository.markLessonCompleted(currentUserId, lessonId, subjectId, practiceScore)
                .onSuccess { _statusBanner.value = "Урок завершён! Прогресс сохранён." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Ошибка сохранения урока" }
        }
    }

    // --- Quiz Engine ---
    private val _activeQuiz = MutableStateFlow<ActiveQuizSession?>(null)
    val activeQuiz: StateFlow<ActiveQuizSession?> = _activeQuiz.asStateFlow()

    fun startQuiz(
        subjectId: String,
        lessonId: String? = null,
        topicTitle: String,
        difficulty: QuizDifficulty,
        grade: Int,
        questionCount: Int
    ) {
        val questions = QuestionBank.buildTestSession(
            subjectId = subjectId,
            lessonId = lessonId,
            difficulty = difficulty,
            grade = grade,
            questionCount = questionCount
        )
        if (questions.isEmpty()) {
            _statusBanner.value = "Не найдены вопросы для выбранного фильтра."
            return
        }
        val subjectTitle = if (subjectId == "all") "Все предметы" else SubjectsCatalog.findSubject(subjectId).title
        _activeQuiz.value = ActiveQuizSession(
            subjectId = subjectId,
            subjectTitle = subjectTitle,
            topicTitle = topicTitle,
            difficulty = difficulty,
            grade = grade,
            questions = questions
        )
    }

    fun startAlgebraMarathon(topic: AlgebraTopic, count: Int = AlgebraQuestionEngine.MAX_QUESTIONS_PER_LESSON) {
        val questions = QuestionBank.algebraQuestionsForLesson(topic, count).shuffled()
        _activeQuiz.value = ActiveQuizSession(
            subjectId = "algebra",
            subjectTitle = "Алгебра",
            topicTitle = "${topic.titleRu} (${questions.size} заданий)",
            difficulty = QuizDifficulty.MEDIUM,
            grade = 8,
            questions = questions
        )
    }

    fun selectQuizOption(index: Int) {
        val current = _activeQuiz.value ?: return
        if (current.answerChecked || current.isFinished) return
        _activeQuiz.value = current.copy(selectedOptionIndex = index)
    }

    fun checkCurrentQuizAnswer() {
        val current = _activeQuiz.value ?: return
        val selected = current.selectedOptionIndex ?: return
        if (current.answerChecked || current.isFinished) return
        val q = current.questions[current.currentIndex]
        val isCorrect = selected == q.correctIndex
        _activeQuiz.value = current.copy(
            answerChecked = true,
            correctCount = current.correctCount + if (isCorrect) 1 else 0
        )
    }

    fun nextQuizQuestion() {
        val current = _activeQuiz.value ?: return
        if (!current.answerChecked) return
        if (current.currentIndex + 1 < current.questions.size) {
            _activeQuiz.value = current.copy(
                currentIndex = current.currentIndex + 1,
                selectedOptionIndex = null,
                answerChecked = false
            )
        } else {
            val finished = current.copy(isFinished = true)
            _activeQuiz.value = finished
            viewModelScope.launch {
                repository.saveQuizResult(
                    userId = currentUserId,
                    subjectId = finished.subjectId,
                    subjectTitle = finished.subjectTitle,
                    topicTitle = finished.topicTitle,
                    difficulty = finished.difficulty,
                    grade = finished.grade,
                    score = finished.correctCount,
                    totalQuestions = finished.questions.size
                ).onSuccess { pts ->
                    _activeQuiz.value = _activeQuiz.value?.copy(pointsEarned = pts)
                }.onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Не удалось сохранить результат"
                }
            }
        }
    }

    fun restartCurrentQuiz() {
        val current = _activeQuiz.value ?: return
        _activeQuiz.value = current.copy(
            questions = current.questions.shuffled(),
            currentIndex = 0,
            selectedOptionIndex = null,
            answerChecked = false,
            correctCount = 0,
            isFinished = false,
            pointsEarned = 0
        )
    }

    fun closeQuiz() {
        _activeQuiz.value = null
    }

    // --- Calculator ---
    private val _calcExpression = MutableStateFlow("")
    val calcExpression: StateFlow<String> = _calcExpression.asStateFlow()

    private val _calcResultPreview = MutableStateFlow("0")
    val calcResultPreview: StateFlow<String> = _calcResultPreview.asStateFlow()

    private val _calcError = MutableStateFlow<String?>(null)
    val calcError: StateFlow<String?> = _calcError.asStateFlow()

    fun onCalcInput(token: String) {
        _calcError.value = null
        when (token) {
            "C" -> {
                _calcExpression.value = ""
                _calcResultPreview.value = "0"
            }
            "DEL" -> {
                val cur = _calcExpression.value
                if (cur.isNotEmpty()) {
                    val updated = cur.dropLast(1)
                    _calcExpression.value = updated
                    updateCalcPreview(updated)
                }
            }
            "=" -> {
                val expr = _calcExpression.value
                if (expr.isBlank()) return
                CalculatorEngine.evaluate(expr)
                    .onSuccess { res ->
                        _calcResultPreview.value = res
                        _calcExpression.value = res
                        viewModelScope.launch {
                            repository.saveCalcHistory(currentUserId, expr, res)
                        }
                    }
                    .onFailure { err ->
                        _calcError.value = err.message ?: "Ошибка вычисления"
                    }
            }
            else -> {
                val updated = _calcExpression.value + token
                _calcExpression.value = updated
                updateCalcPreview(updated)
            }
        }
    }

    fun setCalcFromHistory(expression: String) {
        _calcExpression.value = expression
        updateCalcPreview(expression)
    }

    fun clearCalculatorHistory() {
        viewModelScope.launch {
            repository.clearCalcHistory(currentUserId)
                .onSuccess { _statusBanner.value = "История вычислений очищена" }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Ошибка очистки истории" }
        }
    }

    private fun updateCalcPreview(expr: String) {
        if (expr.isBlank()) {
            _calcResultPreview.value = "0"
            return
        }
        CalculatorEngine.evaluate(expr).onSuccess {
            _calcResultPreview.value = it
        }
    }

    // --- Notes ---
    fun saveNote(
        noteId: String?,
        title: String,
        content: String,
        subjectTag: String,
        colorKey: NoteColorKey,
        pinned: Boolean
    ) {
        viewModelScope.launch {
            repository.saveNote(currentUserId, noteId, title, content, subjectTag, colorKey, pinned)
                .onSuccess { _statusBanner.value = "Заметка сохранена" }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Ошибка сохранения заметки" }
        }
    }

    fun toggleNotePin(noteId: String, pinned: Boolean) {
        viewModelScope.launch {
            repository.toggleNotePin(currentUserId, noteId, pinned)
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            repository.deleteNote(currentUserId, noteId)
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Не удалось удалить заметку" }
        }
    }

    // --- Homework ---
    fun addHomework(title: String, subjectTitle: String, dueDateLabel: String, priority: TaskPriority) {
        viewModelScope.launch {
            repository.addHomework(currentUserId, title, subjectTitle, dueDateLabel, priority)
                .onSuccess { _statusBanner.value = "Задание добавлено в планер" }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Не удалось добавить задание" }
        }
    }

    fun toggleHomework(taskId: String, completed: Boolean) {
        viewModelScope.launch {
            repository.toggleHomeworkCompleted(currentUserId, taskId, completed)
        }
    }

    fun deleteHomework(taskId: String) {
        viewModelScope.launch {
            repository.deleteHomework(currentUserId, taskId)
        }
    }

    // --- Study Timer ---
    private val _timerState = MutableStateFlow(StudyTimerState())
    val timerState: StateFlow<StudyTimerState> = _timerState.asStateFlow()
    private var timerJob: Job? = null

    fun setTimerPreset(minutes: Int) {
        timerJob?.cancel()
        _timerState.value = StudyTimerState(
            presetMinutes = minutes,
            remainingSeconds = minutes * 60,
            isRunning = false
        )
    }

    fun toggleTimerRunning() {
        val current = _timerState.value
        if (current.isRunning) {
            timerJob?.cancel()
            _timerState.value = current.copy(isRunning = false)
        } else {
            val startSec = if (current.remainingSeconds <= 0) current.presetMinutes * 60 else current.remainingSeconds
            _timerState.value = current.copy(remainingSeconds = startSec, isRunning = true)
            timerJob = viewModelScope.launch {
                while (_timerState.value.isRunning && _timerState.value.remainingSeconds > 0) {
                    delay(1000L)
                    val next = _timerState.value.remainingSeconds - 1
                    _timerState.value = _timerState.value.copy(
                        remainingSeconds = next,
                        isRunning = next > 0
                    )
                    if (next == 0) {
                        _statusBanner.value = "Время учебной сессии завершено! Отличная работа!"
                    }
                }
            }
        }
    }

    fun resetTimer() {
        timerJob?.cancel()
        val preset = _timerState.value.presetMinutes
        _timerState.value = StudyTimerState(presetMinutes = preset, remainingSeconds = preset * 60, isRunning = false)
    }

    // --- AI Tutor ---
    private val _aiMessages = MutableStateFlow(
        listOf(
            TutorChatTurn(
                isUser = false,
                text = "Привет! Я ИИ-помощник StudyOS на базе Gemini. Задай вопрос по любой школьной теме, скинь уравнение или попроси разобрать задачу по шагам!"
            )
        )
    )
    val aiMessages: StateFlow<List<TutorChatTurn>> = _aiMessages.asStateFlow()

    private val _aiStreamingText = MutableStateFlow<String?>(null)
    val aiStreamingText: StateFlow<String?> = _aiStreamingText.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    private val _aiConnectionState = MutableStateFlow<AiConnectionState>(AiConnectionState.Checking)
    val aiConnectionState: StateFlow<AiConnectionState> = _aiConnectionState.asStateFlow()

    fun checkAiHealth() {
        viewModelScope.launch {
            _aiConnectionState.value = AiConnectionState.Checking
            aiRepository.checkHealth()
                .onSuccess { info ->
                    _aiConnectionState.value = AiConnectionState.Connected(info)
                }
                .onFailure { err ->
                    _aiConnectionState.value = AiConnectionState.Disconnected(
                        err.localizedMessage ?: "Нет связи с Firebase AI Logic"
                    )
                }
        }
    }

    fun sendAiMessage(prompt: String) {
        val clean = prompt.trim()
        if (clean.isEmpty() || _aiStreamingText.value != null) return
        _aiError.value = null
        val historyBeforeTurn = _aiMessages.value.drop(1) // exclude greeting
        _aiMessages.value = _aiMessages.value + TutorChatTurn(isUser = true, text = clean)
        _aiStreamingText.value = ""

        viewModelScope.launch {
            try {
                var latest = ""
                aiRepository.streamTutorReply(historyBeforeTurn, clean).collect { partial ->
                    latest = partial
                    _aiStreamingText.value = partial
                }
                if (latest.isNotBlank()) {
                    _aiMessages.value = _aiMessages.value + TutorChatTurn(isUser = false, text = latest)
                    _aiConnectionState.value = AiConnectionState.Connected("Подключено (Gemini)")
                } else {
                    _aiError.value = "Модель вернула пустой ответ."
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Tutor message failed", e)
                val msg = e.localizedMessage ?: "Ошибка обращения к Gemini. Проверьте интернет и App Check."
                _aiError.value = msg
                _aiConnectionState.value = AiConnectionState.Disconnected(msg)
            } finally {
                _aiStreamingText.value = null
            }
        }
    }

    fun clearAiChat() {
        _aiError.value = null
        _aiStreamingText.value = null
        _aiMessages.value = listOf(
            TutorChatTurn(
                isUser = false,
                text = "Чат очищен. Какую тему или задачу разберём следующей?"
            )
        )
    }
}
