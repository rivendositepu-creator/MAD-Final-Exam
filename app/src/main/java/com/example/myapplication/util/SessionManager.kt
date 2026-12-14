package com.example.myapplication.util

import android.content.Context
import android.content.SharedPreferences
import com.example.myapplication.model.User

class SessionManager(context: Context) {

    private val pref: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    private val editor: SharedPreferences.Editor = pref.edit()

    companion object {
        private const val PREF_NAME = "AcademicConsultationSession"
        private const val KEY_IS_LOGGED_IN = "isLoggedIn"
        private const val KEY_USER_ID = "userId"
        private const val KEY_USER_NAME = "userName"
        private const val KEY_USER_EMAIL = "userEmail"
        private const val KEY_USER_IDENTIFIER = "userIdentifier"
        private const val KEY_USER_ROLE = "userRole"
        private const val KEY_CURRENT_SEMESTER = "currentSemester"
        
        const val DEFAULT_SEMESTER = "Semester 1 - 2026/2027"
    }

    fun saveUserSession(user: User) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true)
        editor.putLong(KEY_USER_ID, user.id)
        editor.putString(KEY_USER_NAME, user.name)
        editor.putString(KEY_USER_EMAIL, user.email)
        editor.putString(KEY_USER_IDENTIFIER, user.identifier)
        editor.putString(KEY_USER_ROLE, user.role)
        editor.apply()
    }

    fun getUserSession(): User? {
        if (!isLoggedIn()) return null
        return User(
            id = pref.getLong(KEY_USER_ID, -1),
            name = pref.getString(KEY_USER_NAME, "") ?: "",
            email = pref.getString(KEY_USER_EMAIL, "") ?: "",
            identifier = pref.getString(KEY_USER_IDENTIFIER, "") ?: "",
            role = pref.getString(KEY_USER_ROLE, "") ?: ""
        )
    }

    fun isLoggedIn(): Boolean = pref.getBoolean(KEY_IS_LOGGED_IN, false)

    fun logout() {
        editor.clear()
        editor.apply()
    }

    fun getCurrentSemester(): String {
        return pref.getString(KEY_CURRENT_SEMESTER, DEFAULT_SEMESTER) ?: DEFAULT_SEMESTER
    }

    fun setCurrentSemester(semester: String) {
        editor.putString(KEY_CURRENT_SEMESTER, semester)
        editor.apply()
    }
}
