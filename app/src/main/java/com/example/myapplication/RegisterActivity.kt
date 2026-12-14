package com.example.myapplication

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.db.DatabaseHelper
import com.example.myapplication.model.User
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class RegisterActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    private lateinit var roleToggleGroup: MaterialButtonToggleGroup
    private lateinit var etName: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var tilIdentifier: TextInputLayout
    private lateinit var etIdentifier: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var btnRegister: MaterialButton
    private lateinit var tvBackToLogin: TextView

    private var selectedRole = User.ROLE_STUDENT

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        dbHelper = DatabaseHelper(this)

        roleToggleGroup = findViewById(R.id.roleToggleGroupReg)
        etName = findViewById(R.id.etRegName)
        etEmail = findViewById(R.id.etRegEmail)
        tilIdentifier = findViewById(R.id.tilRegIdentifier)
        etIdentifier = findViewById(R.id.etRegIdentifier)
        etPassword = findViewById(R.id.etRegPassword)
        btnRegister = findViewById(R.id.btnRegisterSubmit)
        tvBackToLogin = findViewById(R.id.tvBackToLogin)

        roleToggleGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                if (checkedId == R.id.btnRegRoleLecturer) {
                    selectedRole = User.ROLE_LECTURER
                    tilIdentifier.hint = "NIP (Lecturer ID)"
                } else {
                    selectedRole = User.ROLE_STUDENT
                    tilIdentifier.hint = "NIM (Student ID)"
                }
            }
        }

        btnRegister.setOnClickListener {
            performRegistration()
        }

        tvBackToLogin.setOnClickListener {
            finish()
        }
    }

    private fun performRegistration() {
        val name = etName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val identifier = etIdentifier.text.toString().trim()
        val password = etPassword.text.toString().trim()

        if (name.isEmpty()) {
            etName.error = "Please enter your full name"
            return
        }

        if (email.isEmpty()) {
            etEmail.error = "Please enter your email"
            return
        }

        if (identifier.isEmpty()) {
            val label = if (selectedRole == User.ROLE_STUDENT) "NIM" else "NIP"
            etIdentifier.error = "Please enter your $label"
            return
        }

        if (password.length < 4) {
            etPassword.error = "Password must be at least 4 characters"
            return
        }

        val result = dbHelper.registerUser(name, email, password, identifier, selectedRole)
        if (result != -1L) {
            Toast.makeText(this, "Registration successful! Please login.", Toast.LENGTH_LONG).show()
            finish()
        } else {
            Toast.makeText(this, "Registration failed. Email might already be registered.", Toast.LENGTH_LONG).show()
        }
    }
}
