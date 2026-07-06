package com.example.data.service

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "studymate_prefs")

data class UserSession(
    val isLoggedIn: Boolean,
    val name: String,
    val email: String,
    val profilePicUrl: String,
    val studyStreak: Int = 3,
    val xpPoints: Int = 120,
    val totalStudyHours: Float = 14.5f
)

class AuthManager(private val context: Context) {
    companion object {
        private val KEY_IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        private val KEY_NAME = stringPreferencesKey("user_name")
        private val KEY_EMAIL = stringPreferencesKey("user_email")
        private val KEY_PROFILE_PIC = stringPreferencesKey("user_profile_pic")
        private val KEY_STUDY_STREAK = intPreferencesKey("study_streak")
        private val KEY_XP_POINTS = intPreferencesKey("xp_points")
        private val KEY_STUDY_HOURS = stringPreferencesKey("study_hours") // Store as string to handle floats easily
    }

    val userSession: Flow<UserSession> = context.dataStore.data.map { preferences ->
        val isLoggedIn = preferences[KEY_IS_LOGGED_IN] ?: false
        val name = preferences[KEY_NAME] ?: "Guest User"
        val email = preferences[KEY_EMAIL] ?: "guest@studymate.ai"
        val profilePic = preferences[KEY_PROFILE_PIC] ?: ""
        val streak = preferences[KEY_STUDY_STREAK] ?: 5
        val xp = preferences[KEY_XP_POINTS] ?: 240
        val hours = (preferences[KEY_STUDY_HOURS] ?: "18.5").toFloatOrNull() ?: 18.5f
        
        UserSession(
            isLoggedIn = isLoggedIn,
            name = name,
            email = email,
            profilePicUrl = profilePic,
            studyStreak = streak,
            xpPoints = xp,
            totalStudyHours = hours
        )
    }

    // Helper syntax for preferencesDataStore map/catch
    private fun Flow<Preferences>.mapSession(): Flow<UserSession> {
        return this.map { preferences ->
            val isLoggedIn = preferences[KEY_IS_LOGGED_IN] ?: false
            val name = preferences[KEY_NAME] ?: "Guest User"
            val email = preferences[KEY_EMAIL] ?: "guest@studymate.ai"
            val profilePic = preferences[KEY_PROFILE_PIC] ?: ""
            val streak = preferences[KEY_STUDY_STREAK] ?: 5
            val xp = preferences[KEY_XP_POINTS] ?: 240
            val hours = (preferences[KEY_STUDY_HOURS] ?: "18.5").toFloatOrNull() ?: 18.5f
            UserSession(isLoggedIn, name, email, profilePic, streak, xp, hours)
        }
    }

    suspend fun login(email: String, password: String): Boolean {
        if (email.contains("@") && password.length >= 6) {
            context.dataStore.edit { preferences ->
                preferences[KEY_IS_LOGGED_IN] = true
                preferences[KEY_NAME] = email.substringBefore("@").replaceFirstChar { it.uppercase() }
                preferences[KEY_EMAIL] = email
                preferences[KEY_PROFILE_PIC] = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150"
            }
            return true
        }
        return false
    }

    suspend fun signup(name: String, email: String, password: String): Boolean {
        if (name.isNotEmpty() && email.contains("@") && password.length >= 6) {
            context.dataStore.edit { preferences ->
                preferences[KEY_IS_LOGGED_IN] = true
                preferences[KEY_NAME] = name
                preferences[KEY_EMAIL] = email
                preferences[KEY_PROFILE_PIC] = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150"
                preferences[KEY_STUDY_STREAK] = 1
                preferences[KEY_XP_POINTS] = 50
                preferences[KEY_STUDY_HOURS] = "0.0"
            }
            return true
        }
        return false
    }

    suspend fun loginAsGuest() {
        context.dataStore.edit { preferences ->
            preferences[KEY_IS_LOGGED_IN] = true
            preferences[KEY_NAME] = "Guest Student"
            preferences[KEY_EMAIL] = "guest@studymate.ai"
            preferences[KEY_PROFILE_PIC] = ""
            preferences[KEY_STUDY_STREAK] = 1
            preferences[KEY_XP_POINTS] = 10
            preferences[KEY_STUDY_HOURS] = "0.5"
        }
    }

    suspend fun logout() {
        context.dataStore.edit { preferences ->
            preferences[KEY_IS_LOGGED_IN] = false
            preferences[KEY_NAME] = "Guest User"
            preferences[KEY_EMAIL] = "guest@studymate.ai"
            preferences[KEY_PROFILE_PIC] = ""
        }
    }

    suspend fun incrementXP(points: Int) {
        context.dataStore.edit { preferences ->
            val currentXp = preferences[KEY_XP_POINTS] ?: 240
            preferences[KEY_XP_POINTS] = currentXp + points
        }
    }

    suspend fun updateStudyHours(hoursToAdd: Float) {
        context.dataStore.edit { preferences ->
            val currentHours = (preferences[KEY_STUDY_HOURS] ?: "18.5").toFloatOrNull() ?: 18.5f
            preferences[KEY_STUDY_HOURS] = (currentHours + hoursToAdd).toString()
        }
    }

    suspend fun incrementStreak() {
        context.dataStore.edit { preferences ->
            val currentStreak = preferences[KEY_STUDY_STREAK] ?: 5
            preferences[KEY_STUDY_STREAK] = currentStreak + 1
        }
    }
}
