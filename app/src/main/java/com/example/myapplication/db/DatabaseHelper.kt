package com.example.myapplication.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.myapplication.model.Consultation
import com.example.myapplication.model.User

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "academic_consultation.db"
        private const val DATABASE_VERSION = 2

        // Users Table
        private const val TABLE_USERS = "users"
        private const val KEY_USER_ID = "id"
        private const val KEY_USER_NAME = "name"
        private const val KEY_USER_EMAIL = "email"
        private const val KEY_USER_PASSWORD = "password"
        private const val KEY_USER_IDENTIFIER = "identifier"
        private const val KEY_USER_ROLE = "role"

        // Consultations Table
        private const val TABLE_CONSULTATIONS = "consultations"
        private const val KEY_CONS_ID = "id"
        private const val KEY_CONS_STUDENT_ID = "student_id"
        private const val KEY_CONS_STUDENT_NAME = "student_name"
        private const val KEY_CONS_STUDENT_NIM = "student_nim"
        private const val KEY_CONS_LECTURER_ID = "lecturer_id"
        private const val KEY_CONS_LECTURER_NAME = "lecturer_name"
        private const val KEY_CONS_TOPIC = "topic"
        private const val KEY_CONS_NOTES = "notes"
        private const val KEY_CONS_SEMESTER = "semester"
        private const val KEY_CONS_DATE_CREATED = "date_created"
        private const val KEY_CONS_STATUS = "status"
        private const val KEY_CONS_FEEDBACK = "feedback"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createUsersTable = """
            CREATE TABLE $TABLE_USERS (
                $KEY_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $KEY_USER_NAME TEXT NOT NULL,
                $KEY_USER_EMAIL TEXT NOT NULL UNIQUE,
                $KEY_USER_PASSWORD TEXT NOT NULL,
                $KEY_USER_IDENTIFIER TEXT NOT NULL,
                $KEY_USER_ROLE TEXT NOT NULL
            )
        """.trimIndent()

        val createConsultationsTable = """
            CREATE TABLE $TABLE_CONSULTATIONS (
                $KEY_CONS_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $KEY_CONS_STUDENT_ID INTEGER NOT NULL,
                $KEY_CONS_STUDENT_NAME TEXT NOT NULL,
                $KEY_CONS_STUDENT_NIM TEXT NOT NULL,
                $KEY_CONS_LECTURER_ID INTEGER NOT NULL,
                $KEY_CONS_LECTURER_NAME TEXT NOT NULL,
                $KEY_CONS_TOPIC TEXT NOT NULL,
                $KEY_CONS_NOTES TEXT NOT NULL,
                $KEY_CONS_SEMESTER TEXT NOT NULL,
                $KEY_CONS_DATE_CREATED TEXT NOT NULL,
                $KEY_CONS_STATUS TEXT NOT NULL,
                $KEY_CONS_FEEDBACK TEXT
            )
        """.trimIndent()

        db.execSQL(createUsersTable)
        db.execSQL(createConsultationsTable)

        // Seed default sample accounts for testing
        seedSampleData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CONSULTATIONS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    private fun seedSampleData(db: SQLiteDatabase) {
        // Sample Lecturer
        val cvLecturer = ContentValues().apply {
            put(KEY_USER_NAME, "Dr. Alice Smith, M.Sc.")
            put(KEY_USER_EMAIL, "alice@university.ac.id")
            put(KEY_USER_PASSWORD, "password123")
            put(KEY_USER_IDENTIFIER, "NIP19850101")
            put(KEY_USER_ROLE, User.ROLE_LECTURER)
        }
        val lecturerId = db.insert(TABLE_USERS, null, cvLecturer)

        val cvLecturer2 = ContentValues().apply {
            put(KEY_USER_NAME, "Prof. Bob Johnson, Ph.D.")
            put(KEY_USER_EMAIL, "bob@university.ac.id")
            put(KEY_USER_PASSWORD, "password123")
            put(KEY_USER_IDENTIFIER, "NIP19770202")
            put(KEY_USER_ROLE, User.ROLE_LECTURER)
        }
        db.insert(TABLE_USERS, null, cvLecturer2)

        // Sample Student
        val cvStudent = ContentValues().apply {
            put(KEY_USER_NAME, "John Student")
            put(KEY_USER_EMAIL, "john@student.ac.id")
            put(KEY_USER_PASSWORD, "password123")
            put(KEY_USER_IDENTIFIER, "240101001")
            put(KEY_USER_ROLE, User.ROLE_STUDENT)
        }
        val studentId = db.insert(TABLE_USERS, null, cvStudent)
    }

    // --- User Methods ---

    fun registerUser(name: String, email: String, password: String, identifier: String, role: String): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_USER_NAME, name)
            put(KEY_USER_EMAIL, email)
            put(KEY_USER_PASSWORD, password)
            put(KEY_USER_IDENTIFIER, identifier)
            put(KEY_USER_ROLE, role)
        }
        return db.insert(TABLE_USERS, null, values)
    }

    fun loginUser(input: String, password: String, role: String): User? {
        val db = readableDatabase
        val query = """
            SELECT * FROM $TABLE_USERS 
            WHERE ($KEY_USER_EMAIL = ? OR $KEY_USER_IDENTIFIER = ?) 
            AND $KEY_USER_PASSWORD = ? 
            AND $KEY_USER_ROLE = ?
        """.trimIndent()

        val cursor = db.rawQuery(query, arrayOf(input, input, password, role))
        var user: User? = null
        if (cursor.moveToFirst()) {
            val id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_USER_ID))
            val name = cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_NAME))
            val email = cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_EMAIL))
            val identifier = cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_IDENTIFIER))
            val userRole = cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_ROLE))
            user = User(id, name, email, identifier, userRole)
        }
        cursor.close()
        return user
    }

    fun getUserById(userId: Long): User? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            null,
            "$KEY_USER_ID = ?",
            arrayOf(userId.toString()),
            null, null, null
        )
        var user: User? = null
        if (cursor.moveToFirst()) {
            val id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_USER_ID))
            val name = cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_NAME))
            val email = cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_EMAIL))
            val identifier = cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_IDENTIFIER))
            val role = cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_ROLE))
            user = User(id, name, email, identifier, role)
        }
        cursor.close()
        return user
    }

    fun getStudentsList(): List<User> {
        val list = mutableListOf<User>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            null,
            "$KEY_USER_ROLE = ?",
            arrayOf(User.ROLE_STUDENT),
            null, null, "$KEY_USER_NAME ASC"
        )
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_USER_ID))
                val name = cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_NAME))
                val email = cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_EMAIL))
                val identifier = cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_IDENTIFIER))
                list.add(User(id, name, email, identifier, User.ROLE_STUDENT))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getLecturersList(): List<User> {
        val list = mutableListOf<User>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            null,
            "$KEY_USER_ROLE = ?",
            arrayOf(User.ROLE_LECTURER),
            null, null, "$KEY_USER_NAME ASC"
        )
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_USER_ID))
                val name = cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_NAME))
                val email = cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_EMAIL))
                val identifier = cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_IDENTIFIER))
                list.add(User(id, name, email, identifier, User.ROLE_LECTURER))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    // --- Consultation Methods ---

    fun addConsultation(consultation: Consultation): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_CONS_STUDENT_ID, consultation.studentId)
            put(KEY_CONS_STUDENT_NAME, consultation.studentName)
            put(KEY_CONS_STUDENT_NIM, consultation.studentNim)
            put(KEY_CONS_LECTURER_ID, consultation.lecturerId)
            put(KEY_CONS_LECTURER_NAME, consultation.lecturerName)
            put(KEY_CONS_TOPIC, consultation.topic)
            put(KEY_CONS_NOTES, consultation.notes)
            put(KEY_CONS_SEMESTER, consultation.semester)
            put(KEY_CONS_DATE_CREATED, consultation.dateCreated)
            put(KEY_CONS_STATUS, consultation.status)
            put(KEY_CONS_FEEDBACK, consultation.feedback)
        }
        return db.insert(TABLE_CONSULTATIONS, null, values)
    }

    fun getConsultationsForStudent(studentId: Long): List<Consultation> {
        val list = mutableListOf<Consultation>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_CONSULTATIONS,
            null,
            "$KEY_CONS_STUDENT_ID = ?",
            arrayOf(studentId.toString()),
            null, null, "$KEY_CONS_ID DESC"
        )
        if (cursor.moveToFirst()) {
            do {
                list.add(parseConsultation(cursor))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getConsultationsForLecturer(lecturerId: Long): List<Consultation> {
        val list = mutableListOf<Consultation>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_CONSULTATIONS,
            null,
            "$KEY_CONS_LECTURER_ID = ?",
            arrayOf(lecturerId.toString()),
            null, null, "$KEY_CONS_ID DESC"
        )
        if (cursor.moveToFirst()) {
            do {
                list.add(parseConsultation(cursor))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getAllConsultations(): List<Consultation> {
        val list = mutableListOf<Consultation>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_CONSULTATIONS,
            null, null, null, null, null, "$KEY_CONS_ID DESC"
        )
        if (cursor.moveToFirst()) {
            do {
                list.add(parseConsultation(cursor))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getConsultationById(consultationId: Long): Consultation? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_CONSULTATIONS,
            null,
            "$KEY_CONS_ID = ?",
            arrayOf(consultationId.toString()),
            null, null, null
        )
        var consultation: Consultation? = null
        if (cursor.moveToFirst()) {
            consultation = parseConsultation(cursor)
        }
        cursor.close()
        return consultation
    }

    fun updateConsultationStatusAndFeedback(consultationId: Long, status: String, feedback: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_CONS_STATUS, status)
            put(KEY_CONS_FEEDBACK, feedback)
        }
        val rows = db.update(TABLE_CONSULTATIONS, values, "$KEY_CONS_ID = ?", arrayOf(consultationId.toString()))
        return rows > 0
    }

    fun hasStudentConsultationInSemester(studentId: Long, semester: String): Boolean {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_CONSULTATIONS,
            arrayOf(KEY_CONS_ID),
            "$KEY_CONS_STUDENT_ID = ? AND $KEY_CONS_SEMESTER = ?",
            arrayOf(studentId.toString(), semester),
            null, null, null
        )
        val hasRecord = cursor.count > 0
        cursor.close()
        return hasRecord
    }

    private fun parseConsultation(cursor: android.database.Cursor): Consultation {
        return Consultation(
            id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_CONS_ID)),
            studentId = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_CONS_STUDENT_ID)),
            studentName = cursor.getString(cursor.getColumnIndexOrThrow(KEY_CONS_STUDENT_NAME)),
            studentNim = cursor.getString(cursor.getColumnIndexOrThrow(KEY_CONS_STUDENT_NIM)),
            lecturerId = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_CONS_LECTURER_ID)),
            lecturerName = cursor.getString(cursor.getColumnIndexOrThrow(KEY_CONS_LECTURER_NAME)),
            topic = cursor.getString(cursor.getColumnIndexOrThrow(KEY_CONS_TOPIC)),
            notes = cursor.getString(cursor.getColumnIndexOrThrow(KEY_CONS_NOTES)),
            semester = cursor.getString(cursor.getColumnIndexOrThrow(KEY_CONS_SEMESTER)),
            dateCreated = cursor.getString(cursor.getColumnIndexOrThrow(KEY_CONS_DATE_CREATED)),
            status = cursor.getString(cursor.getColumnIndexOrThrow(KEY_CONS_STATUS)),
            feedback = cursor.getString(cursor.getColumnIndexOrThrow(KEY_CONS_FEEDBACK)) ?: ""
        )
    }
}
