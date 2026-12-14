package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.adapter.LecturerConsultationAdapter
import com.example.myapplication.adapter.LecturerStudentListAdapter
import com.example.myapplication.db.DatabaseHelper
import com.example.myapplication.model.User
import com.example.myapplication.util.SessionManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup

class LecturerMainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager
    private var currentUser: User? = null

    private lateinit var tvLecturerName: TextView
    private lateinit var tvLecturerNip: TextView
    private lateinit var btnLogout: MaterialButton

    private lateinit var tabToggleGroup: MaterialButtonToggleGroup
    private lateinit var tvSectionTitle: TextView
    private lateinit var rvMain: RecyclerView
    private lateinit var tvEmptyState: TextView

    private lateinit var consultationAdapter: LecturerConsultationAdapter
    private lateinit var studentListAdapter: LecturerStudentListAdapter

    private var currentTabIsConsultations = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lecturer_main)

        dbHelper = DatabaseHelper(this)
        sessionManager = SessionManager(this)

        currentUser = sessionManager.getUserSession()
        if (currentUser == null || currentUser?.role != User.ROLE_LECTURER) {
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
        loadData()
    }

    private fun initViews() {
        tvLecturerName = findViewById(R.id.tvLecturerName)
        tvLecturerNip = findViewById(R.id.tvLecturerNip)
        btnLogout = findViewById(R.id.btnLogoutLecturer)

        tabToggleGroup = findViewById(R.id.tabToggleGroupLecturer)
        tvSectionTitle = findViewById(R.id.tvSectionTitle)
        rvMain = findViewById(R.id.rvLecturerMain)
        tvEmptyState = findViewById(R.id.tvEmptyLecturerState)

        currentUser?.let {
            tvLecturerName.text = it.name
            tvLecturerNip.text = "NIP: ${it.identifier}"
        }

        rvMain.layoutManager = LinearLayoutManager(this)

        consultationAdapter = LecturerConsultationAdapter(emptyList()) { consultation ->
            val intent = Intent(this, GiveFeedbackActivity::class.java).apply {
                putExtra("CONSULTATION_ID", consultation.id)
            }
            startActivity(intent)
        }

        val currentSemester = sessionManager.getCurrentSemester()
        studentListAdapter = LecturerStudentListAdapter(emptyList(), currentSemester, dbHelper)
    }

    private fun setupListeners() {
        btnLogout.setOnClickListener {
            sessionManager.logout()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        tabToggleGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                currentTabIsConsultations = (checkedId == R.id.btnTabConsultations)
                loadData()
            }
        }
    }

    private fun loadData() {
        val user = currentUser ?: return

        if (currentTabIsConsultations) {
            tvSectionTitle.text = "Student Consultation Records"
            rvMain.adapter = consultationAdapter

            // Load consultations assigned to this lecturer (or all consultations)
            val list = dbHelper.getConsultationsForLecturer(user.id)
            val consultations = if (list.isNotEmpty()) list else dbHelper.getAllConsultations()

            if (consultations.isEmpty()) {
                tvEmptyState.visibility = View.VISIBLE
                tvEmptyState.text = "No consultation records found from students."
                rvMain.visibility = View.GONE
            } else {
                tvEmptyState.visibility = View.GONE
                rvMain.visibility = View.VISIBLE
                consultationAdapter.updateData(consultations)
            }
        } else {
            tvSectionTitle.text = "Registered Students List"
            rvMain.adapter = studentListAdapter

            val students = dbHelper.getStudentsList()
            if (students.isEmpty()) {
                tvEmptyState.visibility = View.VISIBLE
                tvEmptyState.text = "No registered students found."
                rvMain.visibility = View.GONE
            } else {
                tvEmptyState.visibility = View.GONE
                rvMain.visibility = View.VISIBLE
                studentListAdapter.updateData(students)
            }
        }
    }
}
