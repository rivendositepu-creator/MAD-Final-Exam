package com.example.myapplication.model

data class User(
    val id: Long = 0,
    val name: String,
    val email: String,
    val identifier: String, // NIM for Student, NIP for Lecturer
    val role: String // "STUDENT" or "LECTURER"
) {
    companion object {
        const val ROLE_STUDENT = "STUDENT"
        const val ROLE_LECTURER = "LECTURER"
    }
}
