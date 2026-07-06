package com.example.data.repository

import com.example.data.dao.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

class StudyRepository(
    private val subjectDao: SubjectDao,
    private val plannerTaskDao: PlannerTaskDao,
    private val pomodoroStatsDao: PomodoroStatsDao,
    private val gpaDao: GpaDao,
    private val noteDao: NoteDao,
    private val flashcardDao: FlashcardDao,
    private val quizScoreDao: QuizScoreDao
) {
    // Subjects
    val allSubjects: Flow<List<SubjectEntity>> = subjectDao.getAllSubjects()
    suspend fun getSubjectById(id: Int) = subjectDao.getSubjectById(id)
    suspend fun insertSubject(subject: SubjectEntity) = subjectDao.insert(subject)
    suspend fun updateSubject(subject: SubjectEntity) = subjectDao.update(subject)
    suspend fun deleteSubject(subject: SubjectEntity) = subjectDao.delete(subject)

    // Planner Tasks
    val allTasks: Flow<List<PlannerTaskEntity>> = plannerTaskDao.getAllTasks()
    suspend fun insertTask(task: PlannerTaskEntity) = plannerTaskDao.insert(task)
    suspend fun updateTask(task: PlannerTaskEntity) = plannerTaskDao.update(task)
    suspend fun deleteTask(task: PlannerTaskEntity) = plannerTaskDao.delete(task)

    // Pomodoro Stats
    val allPomodoroStats: Flow<List<PomodoroStatsEntity>> = pomodoroStatsDao.getAllStats()
    suspend fun getPomodoroStatsByDate(dateStr: String) = pomodoroStatsDao.getStatsByDate(dateStr)
    suspend fun insertPomodoroStats(stats: PomodoroStatsEntity) = pomodoroStatsDao.insert(stats)
    suspend fun updatePomodoroStats(stats: PomodoroStatsEntity) = pomodoroStatsDao.update(stats)

    // GPA
    val allSemesters: Flow<List<GpaSemesterEntity>> = gpaDao.getAllSemesters()
    fun getSubjectsForSemester(semesterId: Int): Flow<List<GpaSubjectEntity>> = gpaDao.getSubjectsForSemester(semesterId)
    suspend fun insertSemester(semester: GpaSemesterEntity) = gpaDao.insertSemester(semester)
    suspend fun updateSemester(semester: GpaSemesterEntity) = gpaDao.updateSemester(semester)
    suspend fun deleteSemester(semester: GpaSemesterEntity) {
        gpaDao.deleteSubjectsForSemester(semester.id)
        gpaDao.deleteSemester(semester)
    }
    suspend fun insertGpaSubject(subject: GpaSubjectEntity) = gpaDao.insertSubject(subject)
    suspend fun deleteGpaSubject(subject: GpaSubjectEntity) = gpaDao.deleteSubject(subject)

    // Notes
    val allNotes: Flow<List<NoteEntity>> = noteDao.getAllNotes()
    fun searchNotes(query: String): Flow<List<NoteEntity>> = noteDao.searchNotes(query)
    suspend fun insertNote(note: NoteEntity) = noteDao.insert(note)
    suspend fun updateNote(note: NoteEntity) = noteDao.update(note)
    suspend fun deleteNote(note: NoteEntity) = noteDao.delete(note)

    // Flashcards
    val allFlashcards: Flow<List<FlashcardEntity>> = flashcardDao.getAllFlashcards()
    val unlearnedFlashcards: Flow<List<FlashcardEntity>> = flashcardDao.getUnlearnedFlashcards()
    suspend fun insertFlashcard(flashcard: FlashcardEntity) = flashcardDao.insert(flashcard)
    suspend fun updateFlashcard(flashcard: FlashcardEntity) = flashcardDao.update(flashcard)
    suspend fun deleteFlashcard(flashcard: FlashcardEntity) = flashcardDao.delete(flashcard)

    // Quiz Scores
    val allQuizScores: Flow<List<QuizScoreEntity>> = quizScoreDao.getAllQuizScores()
    suspend fun insertQuizScore(score: QuizScoreEntity) = quizScoreDao.insert(score)
}
