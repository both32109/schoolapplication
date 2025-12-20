package com.example.schoolapplication.auth

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.schoolapplication.R
import com.example.schoolapplication.repositories.AuthRepository
import kotlinx.coroutines.launch

class ActivitySignUp : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_up)

        findViewById<Button>(R.id.btn_signup).setOnClickListener {
            signup()
        }

        findViewById<ImageView>(R.id.btn_back_signup).setOnClickListener {
            finish()
        }
    }

    private fun signup() {
        val name = findViewById<EditText>(R.id.et_name_signup).text.toString().trim()
        val email = findViewById<EditText>(R.id.et_email_signup).text.toString().trim()
        val pass = findViewById<EditText>(R.id.et_password_signup).text.toString()
        val confirm = findViewById<EditText>(R.id.et_confirm_password).text.toString()

        val role =
            if (findViewById<RadioButton>(R.id.rb_teacher).isChecked) "TEACHER" else "STUDENT"

        if (name.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "All fields required", Toast.LENGTH_SHORT).show()
            return
        }

        if (pass != confirm) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                AuthRepository.signup(role, name, email, pass)
                Toast.makeText(
                    this@ActivitySignUp,
                    "Account created. Please log in",
                    Toast.LENGTH_SHORT
                ).show()
                finish() // back to login
            } catch (e: Exception) {
                Toast.makeText(this@ActivitySignUp, "Signup failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

}
