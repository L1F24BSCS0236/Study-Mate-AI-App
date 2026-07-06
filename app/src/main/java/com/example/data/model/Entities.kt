package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val colorHex: String = "#4F46E5",
    val targetAttendance: Int = 75,
    val totalClasses: Int = 0,
    val attendedClasses: Int = 0
) {
    val attendancePercentage: Float
        get() = if (totalClasses > 0) (attendedClasses.toFloat() / totalClasses) * 100f else 0f

    val isBelowThreshold: Boolean
        get() = totalClasses > 0 && attendancePercentage < targetAttendance
}

@Entity(tableName = "planner_tasks")
data class PlannerTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subjectId: Int? = null,
    val title: String,
    val description: String = "",
    val type: String, // "ASSIGNMENT", "QUIZ", "EXAM", "OTHER"
    val dueDate: Long, // Unix timestamp in ms
    val isCompleted: Boolean = false,
    val reminderMinutesBefore: Int = 0
)

@Entity(tableName = "pomodoro_stats")
data class PomodoroStatsEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dateStr: String, // "yyyy-MM-dd"
    val durationMinutes: Int = 0,
    val completedSessions: Int = 0
)

@Entity(tableName = "gpa_semesters")
data class GpaSemesterEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val gpa: Double = 0.0,
    val credits: Double = 0.0
)

@Entity(tableName = "gpa_subjects")
data class GpaSubjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val semesterId: Int,
    val name: String,
    val credits: Double,
    val gradePoint: Double
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val category: String = "General",
    val createdAt: Long = System.currentTimeMillis(),
    val isPinned: Boolean = false,
    val isFavorite: Boolean = false,
    val isChecklist: Boolean = false,
    val checklistJson: String = "" // Simple list items as string e.g. "[]"
)

@Entity(tableName = "flashcards")
data class FlashcardEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val front: String,
    val back: String,
    val isLearned: Boolean = false,
    val nextReviewDate: Long = System.currentTimeMillis(),
    val intervalDays: Int = 1,
    val easeFactor: Double = 2.5
)

@Entity(tableName = "quiz_scores")
data class QuizScoreEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val quizTitle: String,
    val score: Int,
    val totalQuestions: Int,
    val dateStr: String
)
