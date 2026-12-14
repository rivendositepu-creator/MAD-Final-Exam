package com.example.myapplication

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.db.DatabaseHelper
import com.example.myapplication.model.Consultation
import com.example.myapplication.model.User
import com.example.myapplication.util.SessionManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AddConsultationActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager
    private var currentUser: User? = null

    private lateinit var spinnerLecturers: Spinner
    private lateinit var etSemester: TextInputEditText
    private lateinit var etTopic: TextInputEditText
    private lateinit var etNotes: TextInputEditText
    private lateinit var btnSubmit: MaterialButton

    private var lecturersList: List<User> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_consultation)

        dbHelper = DatabaseHelper(this)
        sessionManager = SessionManager(this)

        currentUser = sessionManager.getUserSession()
        if (currentUser == null) {
            finish()
            return
        }

        spinnerLecturers = findViewById(R.id.spinnerLecturers)
        etSemester = findViewById(R.id.etSemester)
        etTopic = findViewById(R.id.etTopic)
        etNotes = findViewById(R.id.etNotes)
        btnSubmit = findViewById(R.id.btnSubmitConsultation)

        etSemester.setText(sessionManager.getCurrentSemester())

        loadLecturersSpinner()

        btnSubmit.setOnClickListener {
            submitConsultation()
        }
    }

    private fun loadLecturersSpinner() {
        lecturersList = dbHelper.getLecturersList()
        val lecturerNames = if (lecturersList.isNotEmpty()) {
            lecturersList.map { "${it.name} (${it.identifier})" }
        } else {
            listOf("No Lecturers Available")
        }

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, lecturerNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerLecturers.adapter = adapter
    }

    private fun submitConsultation() {
        val user = currentUser ?: return

        if (lecturersList.isEmpty()) {
            Toast.makeText(this, "No lecturer available to select.", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedLecturerPos = spinnerLecturers.selectedItemPosition
        if (selectedLecturerPos < 0 || selectedLecturerPos >= lecturersList.size) {
            Toast.makeText(this, "Please select a valid lecturer.", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedLecturer = lecturersList[selectedLecturerPos]
        val semester = etSemester.text.toString().trim()
        val topic = etTopic.text.toString().trim()
        val notes = etNotes.text.toString().trim()

        if (semester.isEmpty()) {
            etSemester.error = "Please enter semester"
            return
        }

        if (topic.isEmpty()) {
            etTopic.error = "Please enter topic/subject"
            return
        }

        if (notes.isEmpty()) {
            etNotes.error = "Please enter consultation details/notes"
            return
        }

        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val dateCreated = dateFormat.format(Date())

        val consultation = Consultation(
            studentId = user.id,
            studentName = user.name,
            studentNim = user.identifier,
            lecturerId = selectedLecturer.id,
            lecturerName = selectedLecturer.name,
            topic = topic,
            notes = notes,
            semester = semester,
            dateCreated = dateCreated,
            status = Consultation.STATUS_PENDING,
            feedback = ""
        )

        val rowId = dbHelper.addConsultation(consultation)
        if (rowId != -1L) {
            Toast.makeText(this, "Academic consultation submitted successfully!", Toast.LENGTH_LONG).show()
            finish()
        } else {
            Toast.makeText(this, "Failed to submit consultation.", Toast.LENGTH_SHORT).show()
        }
    }
}
