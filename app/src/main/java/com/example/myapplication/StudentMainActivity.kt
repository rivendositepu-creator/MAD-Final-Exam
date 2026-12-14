package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.adapter.StudentConsultationAdapter
import com.example.myapplication.db.DatabaseHelper
import com.example.myapplication.model.Consultation
import com.example.myapplication.model.User
import com.example.myapplication.util.SessionManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

class StudentMainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager
    private var currentUser: User? = null

    private lateinit var tvStudentName: TextView
    private lateinit var tvStudentNim: TextView
    private lateinit var btnLogout: MaterialButton

    private lateinit var tvCurrentSemesterLabel: TextView
    private lateinit var cardWarningReminder: MaterialCardView
    private lateinit var tvWarningTitle: TextView
    private lateinit var tvWarningMessage: TextView
    private lateinit var btnQuickAddConsultation: MaterialButton

    private lateinit var btnAddConsultation: MaterialButton
    private lateinit var rvConsultations: RecyclerView
    private lateinit var tvEmptyState: TextView

    private lateinit var adapter: StudentConsultationAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_main)

        dbHelper = DatabaseHelper(this)
        sessionManager = SessionManager(this)

        currentUser = sessionManager.getUserSession()
        if (currentUser == null || currentUser?.role != User.ROLE_STUDENT) {
            sessionManager.logout()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        initViews()
        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        currentUser = sessionManager.getUserSession()
        loadData()
    }

    private fun initViews() {
        tvStudentName = findViewById(R.id.tvStudentName)
        tvStudentNim = findViewById(R.id.tvStudentNim)
        btnLogout = findViewById(R.id.btnLogoutStudent)

        tvCurrentSemesterLabel = findViewById(R.id.tvCurrentSemesterLabel)
        cardWarningReminder = findViewById(R.id.cardWarningReminder)
        tvWarningTitle = findViewById(R.id.tvWarningTitle)
        tvWarningMessage = findViewById(R.id.tvWarningMessage)
        btnQuickAddConsultation = findViewById(R.id.btnQuickAddConsultation)

        btnAddConsultation = findViewById(R.id.btnAddConsultation)
        rvConsultations = findViewById(R.id.rvStudentConsultations)
        tvEmptyState = findViewById(R.id.tvEmptyStudentConsultations)

        currentUser?.let {
            tvStudentName.text = it.name
            tvStudentNim.text = "NIM: ${it.identifier}"
        }

        rvConsultations.layoutManager = LinearLayoutManager(this)
        adapter = StudentConsultationAdapter(emptyList()) { consultation ->
            showConsultationDetailDialog(consultation)
        }
        rvConsultations.adapter = adapter
    }

    private fun setupListeners() {
        btnLogout.setOnClickListener {
            sessionManager.logout()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        btnAddConsultation.setOnClickListener {
            openAddConsultationScreen()
        }

        btnQuickAddConsultation.setOnClickListener {
            openAddConsultationScreen()
        }
    }

    private fun openAddConsultationScreen() {
        val intent = Intent(this, AddConsultationActivity::class.java)
        startActivity(intent)
    }

    private fun loadData() {
        val user = currentUser ?: return
        val currentSemester = sessionManager.getCurrentSemester()
        tvCurrentSemesterLabel.text = "Active Semester: $currentSemester"

        // 1. Check Warning Reminder Logic for current semester
        val hasConsultation = dbHelper.hasStudentConsultationInSemester(user.id, currentSemester)
        if (!hasConsultation) {
            // Show red warning alert banner
            cardWarningReminder.setCardBackgroundColor(ContextCompat.getColor(this, R.color.warning_bg))
            cardWarningReminder.strokeColor = ContextCompat.getColor(this, R.color.warning_border)
            tvWarningTitle.text = "⚠️ REMINDER WARNING"
            tvWarningTitle.setTextColor(ContextCompat.getColor(this, R.color.warning_text))
            tvWarningMessage.text = "You have not submitted any academic consultation record for $currentSemester. Please make a consultation record as required."
            tvWarningMessage.setTextColor(ContextCompat.getColor(this, R.color.warning_text))
            btnQuickAddConsultation.visibility = View.VISIBLE
        } else {
            // Show green active banner
            cardWarningReminder.setCardBackgroundColor(ContextCompat.getColor(this, R.color.success_bg))
            cardWarningReminder.strokeColor = ContextCompat.getColor(this, R.color.success_border)
            tvWarningTitle.text = "✅ CONSULTATION UP TO DATE"
            tvWarningTitle.setTextColor(ContextCompat.getColor(this, R.color.success_text))
            tvWarningMessage.text = "You have active consultation record(s) for $currentSemester."
            tvWarningMessage.setTextColor(ContextCompat.getColor(this, R.color.success_text))
            btnQuickAddConsultation.visibility = View.GONE
        }

        // 2. Load Student's Consultations List
        val consultations = dbHelper.getConsultationsForStudent(user.id)
        if (consultations.isEmpty()) {
            tvEmptyState.visibility = View.VISIBLE
            rvConsultations.visibility = View.GONE
        } else {
            tvEmptyState.visibility = View.GONE
            rvConsultations.visibility = View.VISIBLE
            adapter.updateData(consultations)
        }
    }

    private fun showConsultationDetailDialog(consultation: Consultation) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Consultation Details")

        val message = """
            Topic: ${consultation.topic}
            Lecturer: ${consultation.lecturerName}
            Semester: ${consultation.semester}
            Date: ${consultation.dateCreated}
            Status: ${consultation.status}
            
            ------------------------------------
            Student Notes:
            ${consultation.notes}
            
            ------------------------------------
            Lecturer Feedback:
            ${if (consultation.feedback.isNotBlank()) consultation.feedback else "(No feedback provided yet)"}
        """.trimIndent()

        builder.setMessage(message)
        builder.setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
        builder.create().show()
    }
}
