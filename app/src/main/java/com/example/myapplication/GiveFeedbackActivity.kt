package com.example.myapplication

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.db.DatabaseHelper
import com.example.myapplication.model.Consultation
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.textfield.TextInputEditText

class GiveFeedbackActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private var consultationId: Long = -1
    private var currentConsultation: Consultation? = null

    private lateinit var tvDetailStudent: TextView
    private lateinit var tvDetailSemesterDate: TextView
    private lateinit var tvDetailTopic: TextView
    private lateinit var tvDetailNotes: TextView

    private lateinit var statusToggleGroup: MaterialButtonToggleGroup
    private lateinit var etFeedbackText: TextInputEditText
    private lateinit var btnSaveFeedback: MaterialButton

    private var selectedStatus = Consultation.STATUS_APPROVED

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_give_feedback)

        dbHelper = DatabaseHelper(this)

        consultationId = intent.getLongExtra("CONSULTATION_ID", -1)
        if (consultationId == -1L) {
            Toast.makeText(this, "Invalid consultation record.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        initViews()
        loadConsultationDetail()

        statusToggleGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                selectedStatus = when (checkedId) {
                    R.id.btnStatusApprove -> Consultation.STATUS_APPROVED
                    R.id.btnStatusReject -> Consultation.STATUS_REJECTED
                    else -> Consultation.STATUS_PENDING
                }
            }
        }

        btnSaveFeedback.setOnClickListener {
            saveFeedbackAndStatus()
        }
    }

    private fun initViews() {
        tvDetailStudent = findViewById(R.id.tvDetailStudent)
        tvDetailSemesterDate = findViewById(R.id.tvDetailSemesterDate)
        tvDetailTopic = findViewById(R.id.tvDetailTopic)
        tvDetailNotes = findViewById(R.id.tvDetailNotes)

        statusToggleGroup = findViewById(R.id.statusToggleGroup)
        etFeedbackText = findViewById(R.id.etFeedbackText)
        btnSaveFeedback = findViewById(R.id.btnSaveFeedback)
    }

    private fun loadConsultationDetail() {
        val consultation = dbHelper.getConsultationById(consultationId)
        if (consultation == null) {
            Toast.makeText(this, "Consultation not found.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        currentConsultation = consultation

        tvDetailStudent.text = "Student: ${consultation.studentName} (NIM: ${consultation.studentNim})"
        tvDetailSemesterDate.text = "${consultation.semester} • Date: ${consultation.dateCreated}"
        tvDetailTopic.text = consultation.topic
        tvDetailNotes.text = consultation.notes

        if (consultation.feedback.isNotBlank()) {
            etFeedbackText.setText(consultation.feedback)
        }

        selectedStatus = consultation.status
        when (consultation.status) {
            Consultation.STATUS_APPROVED -> statusToggleGroup.check(R.id.btnStatusApprove)
            Consultation.STATUS_REJECTED -> statusToggleGroup.check(R.id.btnStatusReject)
            else -> statusToggleGroup.check(R.id.btnStatusPending)
        }
    }

    private fun saveFeedbackAndStatus() {
        val feedback = etFeedbackText.text.toString().trim()

        val success = dbHelper.updateConsultationStatusAndFeedback(
            consultationId = consultationId,
            status = selectedStatus,
            feedback = feedback
        )

        if (success) {
            Toast.makeText(this, "Feedback and status updated successfully!", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Failed to update feedback.", Toast.LENGTH_SHORT).show()
        }
    }
}
