package com.example.data.dao

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectDao {
    @Query("SELECT * FROM subjects")
    fun getAllSubjects(): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subjects WHERE id = :id")
    suspend fun getSubjectById(id: Int): SubjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(subject: SubjectEntity): Long

    @Update
    suspend fun update(subject: SubjectEntity)

    @Delete
    suspend fun delete(subject: SubjectEntity)
}

@Dao
interface PlannerTaskDao {
    @Query("SELECT * FROM planner_tasks ORDER BY dueDate ASC")
    fun getAllTasks(): Flow<List<PlannerTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: PlannerTaskEntity): Long

    @Update
    suspend fun update(task: PlannerTaskEntity)

    @Delete
    suspend fun delete(task: PlannerTaskEntity)
}

@Dao
interface PomodoroStatsDao {
    @Query("SELECT * FROM pomodoro_stats")
    fun getAllStats(): Flow<List<PomodoroStatsEntity>>

    @Query("SELECT * FROM pomodoro_stats WHERE dateStr = :dateStr")
    suspend fun getStatsByDate(dateStr: String): PomodoroStatsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(stats: PomodoroStatsEntity): Long

    @Update
    suspend fun update(stats: PomodoroStatsEntity)
}

@Dao
interface GpaDao {
    @Query("SELECT * FROM gpa_semesters")
    fun getAllSemesters(): Flow<List<GpaSemesterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSemester(semester: GpaSemesterEntity): Long

    @Update
    suspend fun updateSemester(semester: GpaSemesterEntity)

    @Delete
    suspend fun deleteSemester(semester: GpaSemesterEntity)

    @Query("SELECT * FROM gpa_subjects WHERE semesterId = :semesterId")
    fun getSubjectsForSemester(semesterId: Int): Flow<List<GpaSubjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubject(subject: GpaSubjectEntity): Long

    @Delete
    suspend fun deleteSubject(subject: GpaSubjectEntity)

    @Query("DELETE FROM gpa_subjects WHERE semesterId = :semesterId")
    suspend fun deleteSubjectsForSemester(semesterId: Int)
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY isPinned DESC, createdAt DESC")
    fun getAllNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%'")
    fun searchNotes(query: String): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: NoteEntity): Long

    @Update
    suspend fun update(note: NoteEntity)

    @Delete
    suspend fun delete(note: NoteEntity)
}

@Dao
interface FlashcardDao {
    @Query("SELECT * FROM flashcards")
    fun getAllFlashcards(): Flow<List<FlashcardEntity>>

    @Query("SELECT * FROM flashcards WHERE isLearned = 0")
    fun getUnlearnedFlashcards(): Flow<List<FlashcardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(flashcard: FlashcardEntity): Long

    @Update
    suspend fun update(flashcard: FlashcardEntity)

    @Delete
    suspend fun delete(flashcard: FlashcardEntity)
}

@Dao
interface QuizScoreDao {
    @Query("SELECT * FROM quiz_scores ORDER BY id DESC")
    fun getAllQuizScores(): Flow<List<QuizScoreEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(score: QuizScoreEntity): Long
}
