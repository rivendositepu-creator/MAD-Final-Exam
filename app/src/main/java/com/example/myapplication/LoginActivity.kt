package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.db.DatabaseHelper
import com.example.myapplication.model.User
import com.example.myapplication.util.SessionManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class LoginActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager

    private lateinit var roleToggleGroup: MaterialButtonToggleGroup
    private lateinit var tilIdentifier: TextInputLayout
    private lateinit var etIdentifier: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var btnLogin: MaterialButton
    private lateinit var tvRegister: TextView

    private var selectedRole = User.ROLE_STUDENT

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        dbHelper = DatabaseHelper(this)
        sessionManager = SessionManager(this)

        // Check if already logged in
        if (sessionManager.isLoggedIn()) {
            val user = sessionManager.getUserSession()
            if (user != null) {
                navigateToDashboard(user)
                return
            }
        }

        setContentView(R.layout.activity_login)

        roleToggleGroup = findViewById(R.id.roleToggleGroup)
        tilIdentifier = findViewById(R.id.tilIdentifier)
        etIdentifier = findViewById(R.id.etIdentifier)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        tvRegister = findViewById(R.id.tvRegister)

        roleToggleGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                if (checkedId == R.id.btnRoleLecturer) {
                    selectedRole = User.ROLE_LECTURER
                    tilIdentifier.hint = "Email or NIP"
                } else {
                    selectedRole = User.ROLE_STUDENT
                    tilIdentifier.hint = "Email or NIM"
                }
            }
        }

        btnLogin.setOnClickListener {
            performLogin()
        }

        tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun performLogin() {
        val input = etIdentifier.text.toString().trim()
        val password = etPassword.text.toString().trim()

        if (input.isEmpty()) {
            etIdentifier.error = "Please enter your Email, NIM, or NIP"
            return
        }

        if (password.isEmpty()) {
            etPassword.error = "Please enter your password"
            return
        }

        val user = dbHelper.loginUser(input, password, selectedRole)
        if (user != null) {
            sessionManager.saveUserSession(user)
            Toast.makeText(this, "Welcome back, ${user.name}!", Toast.LENGTH_SHORT).show()
            navigateToDashboard(user)
        } else {
            Toast.makeText(this, "Invalid credentials or wrong role selected.", Toast.LENGTH_LONG).show()
        }
    }

    private fun navigateToDashboard(user: User) {
        val intent = if (user.role == User.ROLE_LECTURER) {
            Intent(this, LecturerMainActivity::class.java)
        } else {
            Intent(this, StudentMainActivity::class.java)
        }
        startActivity(intent)
        finish()
    }
}
