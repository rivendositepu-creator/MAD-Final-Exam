package com.example.myapplication.model

data class Consultation(
    val id: Long = 0,
    val studentId: Long,
    val studentName: String,
    val studentNim: String,
    val lecturerId: Long,
    val lecturerName: String,
    val topic: String,
    val notes: String,
    val semester: String,
    val dateCreated: String,
    val status: String = STATUS_PENDING, // PENDING, APPROVED, REJECTED
    val feedback: String = ""
) {
    companion object {
        const val STATUS_PENDING = "PENDING"
        const val STATUS_APPROVED = "APPROVED"
        const val STATUS_REJECTED = "REJECTED"
    }
}
