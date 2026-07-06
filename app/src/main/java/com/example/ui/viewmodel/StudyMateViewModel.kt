package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.model.*
import com.example.data.repository.StudyRepository
import com.example.data.service.AuthManager
import com.example.data.service.GeminiService
import com.example.data.service.UserSession
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalCoroutinesApi::class)
class StudyMateViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = StudyRepository(
        database.subjectDao(),
        database.plannerTaskDao(),
        database.pomodoroStatsDao(),
        database.gpaDao(),
        database.noteDao(),
        database.flashcardDao(),
        database.quizScoreDao()
    )
    val authManager = AuthManager(application)
    private val geminiService = GeminiService()

    // Auth state
    val userSession: StateFlow<UserSession> = authManager.userSession
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserSession(false, "Loading...", "", "", 0, 0, 0f)
        )

    // Subjects
    val subjects: StateFlow<List<SubjectEntity>> = repository.allSubjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Tasks
    val tasks: StateFlow<List<PlannerTaskEntity>> = repository.allTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Notes
    private val _noteQuery = MutableStateFlow("")
    val noteQuery: StateFlow<String> = _noteQuery.asStateFlow()

    val notes: StateFlow<List<NoteEntity>> = _noteQuery
        .flatMapLatest { query ->
            if (query.isBlank()) repository.allNotes else repository.searchNotes(query)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Flashcards
    val flashcards: StateFlow<List<FlashcardEntity>> = repository.allFlashcards
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unlearnedFlashcards: StateFlow<List<FlashcardEntity>> = repository.unlearnedFlashcards
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Quiz Scores
    val quizScores: StateFlow<List<QuizScoreEntity>> = repository.allQuizScores
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // GPA Semesters
    val semesters: StateFlow<List<GpaSemesterEntity>> = repository.allSemesters
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Semester Subjects
    private val _selectedSemesterId = MutableStateFlow<Int?>(null)
    val selectedSemesterId: StateFlow<Int?> = _selectedSemesterId.asStateFlow()

    val semesterSubjects: StateFlow<List<GpaSubjectEntity>> = _selectedSemesterId
        .flatMapLatest { id ->
            if (id != null) repository.getSubjectsForSemester(id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Pomodoro Timer State
    private val _pomodoroSecondsRemaining = MutableStateFlow(25 * 60)
    val pomodoroSecondsRemaining: StateFlow<Int> = _pomodoroSecondsRemaining.asStateFlow()

    private val _isPomodoroRunning = MutableStateFlow(false)
    val isPomodoroRunning: StateFlow<Boolean> = _isPomodoroRunning.asStateFlow()

    private val _pomodoroPhase = MutableStateFlow("WORK") // "WORK" or "BREAK"
    val pomodoroPhase: StateFlow<String> = _pomodoroPhase.asStateFlow()

    private val _selectedMusic = MutableStateFlow("None")
    val selectedMusic: StateFlow<String> = _selectedMusic.asStateFlow()

    private var pomodoroJob: Job? = null

    // AI Chat UI State
    data class ChatMessage(val sender: String, val text: String, val timestamp: Long = System.currentTimeMillis())
    
    private val _chatHistory = MutableStateFlow<List<ChatMessage>>(
        listOf(ChatMessage("AI", "Hi! I am **StudyMate AI**, your smart tutor. Ask me to explain concepts, summarize notes, solve programming questions, or create quizzes!"))
    )
    val chatHistory: StateFlow<List<ChatMessage>> = _chatHistory.asStateFlow()

    private val _isAiTyping = MutableStateFlow(false)
    val isAiTyping: StateFlow<Boolean> = _isAiTyping.asStateFlow()

    // Generated Quiz State
    data class QuizQuestion(val question: String, val type: String, val options: List<String>, val answer: String)
    
    private val _activeQuiz = MutableStateFlow<List<QuizQuestion>>(emptyList())
    val activeQuiz: StateFlow<List<QuizQuestion>> = _activeQuiz.asStateFlow()

    private val _currentQuizIndex = MutableStateFlow(0)
    val currentQuizIndex: StateFlow<Int> = _currentQuizIndex.asStateFlow()

    private val _quizScore = MutableStateFlow(0)
    val quizScore: StateFlow<Int> = _quizScore.asStateFlow()

    private val _quizFinished = MutableStateFlow(false)
    val quizFinished: StateFlow<Boolean> = _quizFinished.asStateFlow()

    // Active Document Content
    private val _documentSummary = MutableStateFlow<String?>(null)
    val documentSummary: StateFlow<String?> = _documentSummary.asStateFlow()

    // Motivational Quote
    private val quotes = listOf(
        "Believe you can and you're halfway there. — Theodore Roosevelt",
        "The only way to learn mathematics is to do mathematics. — Paul Halmos",
        "Success is the sum of small efforts, repeated day in and day out. — Robert Collier",
        "The mind is not a vessel to be filled, but a fire to be kindled. — Plutarch",
        "It always seems impossible until it's done. — Nelson Mandela",
        "Focus on being productive instead of busy. — Tim Ferriss",
        "An investment in knowledge pays the best interest. — Benjamin Franklin"
    )
    private val _motivationalQuote = MutableStateFlow(quotes.random())
    val motivationalQuote: StateFlow<String> = _motivationalQuote.asStateFlow()

    init {
        // Automatically set a randomized quote on launch
        _motivationalQuote.value = quotes.random()
        loadTodayPomodoroStats()
    }

    // Auth methods
    fun login(email: String, password: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val success = authManager.login(email, password)
            if (success) {
                onSuccess()
            } else {
                onError("Invalid credentials. Enter a valid email and 6+ character password.")
            }
        }
    }

    fun signup(name: String, email: String, password: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val success = authManager.signup(name, email, password)
            if (success) {
                onSuccess()
            } else {
                onError("Please fill in all fields correctly (password 6+ chars).")
            }
        }
    }

    fun loginAsGuest(onSuccess: () -> Unit) {
        viewModelScope.launch {
            authManager.loginAsGuest()
            onSuccess()
        }
    }

    fun logout(onSuccess: () -> Unit) {
        viewModelScope.launch {
            authManager.logout()
            onSuccess()
        }
    }

    // Subjects
    fun addSubject(name: String, colorHex: String, targetAttendance: Int) {
        viewModelScope.launch {
            repository.insertSubject(
                SubjectEntity(
                    name = name,
                    colorHex = colorHex,
                    targetAttendance = targetAttendance
                )
            )
            authManager.incrementXP(10)
        }
    }

    fun updateSubjectAttendance(subject: SubjectEntity, attend: Boolean) {
        viewModelScope.launch {
            val updated = subject.copy(
                totalClasses = subject.totalClasses + 1,
                attendedClasses = subject.attendedClasses + (if (attend) 1 else 0)
            )
            repository.updateSubject(updated)
            authManager.incrementXP(5)
        }
    }

    fun resetAttendance(subject: SubjectEntity) {
        viewModelScope.launch {
            repository.updateSubject(subject.copy(totalClasses = 0, attendedClasses = 0))
        }
    }

    fun deleteSubject(subject: SubjectEntity) {
        viewModelScope.launch {
            repository.deleteSubject(subject)
        }
    }

    // Tasks
    fun addTask(title: String, description: String, type: String, dueDate: Long, subjectId: Int? = null) {
        viewModelScope.launch {
            repository.insertTask(
                PlannerTaskEntity(
                    title = title,
                    description = description,
                    type = type,
                    dueDate = dueDate,
                    subjectId = subjectId
                )
            )
            authManager.incrementXP(15)
        }
    }

    fun toggleTaskCompleted(task: PlannerTaskEntity) {
        viewModelScope.launch {
            val updated = task.copy(isCompleted = !task.isCompleted)
            repository.updateTask(updated)
            if (updated.isCompleted) {
                authManager.incrementXP(20)
            }
        }
    }

    fun deleteTask(task: PlannerTaskEntity) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    // GPA Semesters
    fun selectSemester(semesterId: Int?) {
        _selectedSemesterId.value = semesterId
    }

    fun addSemester(name: String) {
        viewModelScope.launch {
            repository.insertSemester(GpaSemesterEntity(name = name))
        }
    }

    fun deleteSemester(semester: GpaSemesterEntity) {
        viewModelScope.launch {
            repository.deleteSemester(semester)
            if (_selectedSemesterId.value == semester.id) {
                _selectedSemesterId.value = null
            }
        }
    }

    fun addGpaSubject(semesterId: Int, name: String, credits: Double, gradePoint: Double) {
        viewModelScope.launch {
            repository.insertGpaSubject(
                GpaSubjectEntity(
                    semesterId = semesterId,
                    name = name,
                    credits = credits,
                    gradePoint = gradePoint
                )
            )
            recalculateSemesterGpa(semesterId)
        }
    }

    fun deleteGpaSubject(subject: GpaSubjectEntity) {
        viewModelScope.launch {
            repository.deleteGpaSubject(subject)
            recalculateSemesterGpa(subject.semesterId)
        }
    }

    private suspend fun recalculateSemesterGpa(semesterId: Int) {
        repository.getSubjectsForSemester(semesterId).firstOrNull()?.let { list ->
            val totalCredits = list.sumOf { it.credits }
            val weightedPoints = list.sumOf { it.credits * it.gradePoint }
            val gpa = if (totalCredits > 0) weightedPoints / totalCredits else 0.0
            
            repository.allSemesters.firstOrNull()?.find { it.id == semesterId }?.let { semester ->
                repository.updateSemester(
                    semester.copy(gpa = gpa, credits = totalCredits)
                )
            }
        }
    }

    // Notes
    fun setNoteQuery(query: String) {
        _noteQuery.value = query
    }

    fun addNote(title: String, content: String, category: String, isChecklist: Boolean = false, jsonChecklist: String = "") {
        viewModelScope.launch {
            repository.insertNote(
                NoteEntity(
                    title = title,
                    content = content,
                    category = category,
                    isChecklist = isChecklist,
                    checklistJson = jsonChecklist
                )
            )
            authManager.incrementXP(10)
        }
    }

    fun updateNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.updateNote(note)
        }
    }

    fun toggleNotePinned(note: NoteEntity) {
        viewModelScope.launch {
            repository.updateNote(note.copy(isPinned = !note.isPinned))
        }
    }

    fun toggleNoteFavorite(note: NoteEntity) {
        viewModelScope.launch {
            repository.updateNote(note.copy(isFavorite = !note.isFavorite))
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.deleteNote(note)
        }
    }

    // Flashcards
    fun addFlashcard(front: String, back: String) {
        viewModelScope.launch {
            repository.insertFlashcard(FlashcardEntity(front = front, back = back))
            authManager.incrementXP(10)
        }
    }

    fun markFlashcardLearned(card: FlashcardEntity, learned: Boolean) {
        viewModelScope.launch {
            val updated = card.copy(
                isLearned = learned,
                nextReviewDate = if (learned) System.currentTimeMillis() + (card.intervalDays * 2 * 24 * 60 * 60 * 1000L) else System.currentTimeMillis()
            )
            repository.updateFlashcard(updated)
            authManager.incrementXP(5)
        }
    }

    fun deleteFlashcard(card: FlashcardEntity) {
        viewModelScope.launch {
            repository.deleteFlashcard(card)
        }
    }

    // Pomodoro Timer Core Methods
    fun startPomodoro() {
        if (_isPomodoroRunning.value) return
        _isPomodoroRunning.value = true
        pomodoroJob = viewModelScope.launch {
            while (_isPomodoroRunning.value && _pomodoroSecondsRemaining.value > 0) {
                delay(1000)
                _pomodoroSecondsRemaining.value -= 1
            }
            if (_pomodoroSecondsRemaining.value == 0) {
                onPomodoroFinished()
            }
        }
    }

    fun pausePomodoro() {
        _isPomodoroRunning.value = false
        pomodoroJob?.cancel()
    }

    fun resetPomodoro() {
        pausePomodoro()
        _pomodoroSecondsRemaining.value = if (_pomodoroPhase.value == "WORK") 25 * 60 else 5 * 60
    }

    fun setCustomTimer(minutes: Int) {
        pausePomodoro()
        _pomodoroSecondsRemaining.value = minutes * 60
    }

    fun setMusic(track: String) {
        _selectedMusic.value = track
    }

    private fun onPomodoroFinished() {
        viewModelScope.launch {
            val phase = _pomodoroPhase.value
            if (phase == "WORK") {
                _pomodoroPhase.value = "BREAK"
                _pomodoroSecondsRemaining.value = 5 * 60
                // Increment study hours locally
                authManager.updateStudyHours(25f / 60f)
                authManager.incrementXP(40)
                savePomodoroSessionStats(25)
            } else {
                _pomodoroPhase.value = "WORK"
                _pomodoroSecondsRemaining.value = 25 * 60
            }
            _isPomodoroRunning.value = false
        }
    }

    private fun savePomodoroSessionStats(minutes: Int) {
        viewModelScope.launch {
            val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val existing = repository.getPomodoroStatsByDate(todayStr)
            if (existing != null) {
                repository.updatePomodoroStats(
                    existing.copy(
                        durationMinutes = existing.durationMinutes + minutes,
                        completedSessions = existing.completedSessions + 1
                    )
                )
            } else {
                repository.insertPomodoroStats(
                    PomodoroStatsEntity(
                        dateStr = todayStr,
                        durationMinutes = minutes,
                        completedSessions = 1
                    )
                )
            }
        }
    }

    private fun loadTodayPomodoroStats() {
        // Pre-populate some stats for visualization if database is empty
        viewModelScope.launch {
            val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val existing = repository.getPomodoroStatsByDate(todayStr)
            if (existing == null) {
                repository.insertPomodoroStats(PomodoroStatsEntity(0, todayStr, 50, 2))
            }
        }
    }

    // AI Study Assistant Chat Methods
    fun sendChatMessage(text: String) {
        if (text.isBlank()) return
        val userMsg = ChatMessage("User", text)
        _chatHistory.value = _chatHistory.value + userMsg
        _isAiTyping.value = true

        viewModelScope.launch {
            val answer = geminiService.generateContent(text, "You are StudyMate AI, a top-tier student study mentor and tutor. Provide clean markdown format answers.")
            _chatHistory.value = _chatHistory.value + ChatMessage("AI", answer)
            _isAiTyping.value = false
            authManager.incrementXP(5)
        }
    }

    fun explainConceptWithAi(concept: String) {
        _isAiTyping.value = true
        _chatHistory.value = _chatHistory.value + ChatMessage("User", "Explain step-by-step: $concept")
        viewModelScope.launch {
            val answer = geminiService.explainConcept(concept)
            _chatHistory.value = _chatHistory.value + ChatMessage("AI", answer)
            _isAiTyping.value = false
        }
    }

    fun summarizeNoteWithAi(note: NoteEntity) {
        _isAiTyping.value = true
        _chatHistory.value = _chatHistory.value + ChatMessage("User", "Please summarize my note: '${note.title}'")
        viewModelScope.launch {
            val answer = geminiService.summarizeText("${note.title}\n\n${note.content}")
            _chatHistory.value = _chatHistory.value + ChatMessage("AI", answer)
            _isAiTyping.value = false
            authManager.incrementXP(10)
        }
    }

    // Document summaries simulation & AI OCR
    fun uploadDocumentAndSummarize(fileName: String, content: String) {
        _isAiTyping.value = true
        _chatHistory.value = _chatHistory.value + ChatMessage("User", "Uploaded document: $fileName. Please analyze it.")
        viewModelScope.launch {
            val summary = geminiService.summarizeText(content)
            _documentSummary.value = summary
            _chatHistory.value = _chatHistory.value + ChatMessage("AI", "I have summarized your uploaded document **$fileName**:\n\n$summary")
            _isAiTyping.value = false
            authManager.incrementXP(20)
        }
    }

    fun clearDocumentSummary() {
        _documentSummary.value = null
    }

    // AI Quiz generation core
    fun generateQuizFromNoteWithAi(note: NoteEntity) {
        _isAiTyping.value = true
        viewModelScope.launch {
            val rawJson = geminiService.generateQuizFromText(note.content)
            try {
                val questions = parseQuizJson(rawJson)
                if (questions.isNotEmpty()) {
                    _activeQuiz.value = questions
                    _currentQuizIndex.value = 0
                    _quizScore.value = 0
                    _quizFinished.value = false
                    authManager.incrementXP(15)
                } else {
                    generateMockQuizFallback(note.title)
                }
            } catch (e: Exception) {
                generateMockQuizFallback(note.title)
            } finally {
                _isAiTyping.value = false
            }
        }
    }

    private fun generateMockQuizFallback(topic: String) {
        val mockQuestions = listOf(
            QuizQuestion(
                "What is the primary key concept discussed in $topic?",
                "MCQ",
                listOf("Main Theme A", "Supporting Point B", "Irrelevant Fact C", "Context Detail D"),
                "Main Theme A"
            ),
            QuizQuestion(
                "StudyMate AI makes studying more interactive and structured.",
                "TRUE_FALSE",
                listOf("True", "False"),
                "True"
            ),
            QuizQuestion(
                "Fill in the blank: Spaced repetition helps retention of [blank].",
                "FILL_IN",
                listOf("concepts", "distractions", "fatigue"),
                "concepts"
            )
        )
        _activeQuiz.value = mockQuestions
        _currentQuizIndex.value = 0
        _quizScore.value = 0
        _quizFinished.value = false
    }

    private fun parseQuizJson(jsonStr: String): List<QuizQuestion> {
        val list = mutableListOf<QuizQuestion>()
        val trimmed = jsonStr.trim().removeSurrounding("```json", "```").trim()
        val array = JSONArray(trimmed)
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val question = obj.getString("question")
            val type = obj.optString("type", "MCQ")
            val optionsJson = obj.getJSONArray("options")
            val options = mutableListOf<String>()
            for (j in 0 until optionsJson.length()) {
                options.add(optionsJson.getString(j))
            }
            val answer = obj.getString("answer")
            list.add(QuizQuestion(question, type, options, answer))
        }
        return list
    }

    fun submitQuizAnswer(answer: String) {
        val current = _activeQuiz.value.getOrNull(_currentQuizIndex.value) ?: return
        if (answer.trim().lowercase() == current.answer.trim().lowercase()) {
            _quizScore.value += 1
            viewModelScope.launch { authManager.incrementXP(10) }
        }

        if (_currentQuizIndex.value < _activeQuiz.value.size - 1) {
            _currentQuizIndex.value += 1
        } else {
            _quizFinished.value = true
            // Save to database
            viewModelScope.launch {
                val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                repository.insertQuizScore(
                    QuizScoreEntity(
                        quizTitle = "Quiz on AI Study Materials",
                        score = _quizScore.value,
                        totalQuestions = _activeQuiz.value.size,
                        dateStr = todayStr
                    )
                )
                authManager.incrementXP(30)
            }
        }
    }

    fun resetQuiz() {
        _activeQuiz.value = emptyList()
        _currentQuizIndex.value = 0
        _quizScore.value = 0
        _quizFinished.value = false
    }
}
