package com.example.schoolapplication.auth

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.schoolapplication.R
import com.example.schoolapplication.models.UserSession
import com.example.schoolapplication.repositories.AuthRepository
import com.example.schoolapplication.repositories.ClassroomRepository
import com.example.schoolapplication.student.home.StudentHomePage
import com.example.schoolapplication.teacher.TeacherHomePage
import com.example.schoolapplication.universal.classes.ActivityClassesPage
import com.example.schoolapplication.universal.classmaterials.ActivitySpecificClass_ClassMaterial
import com.example.schoolapplication.utils.IntentKeys
import kotlinx.coroutines.launch

class ActivityLogin : AppCompatActivity() {

    private lateinit var role: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        role = intent.getStringExtra(IntentKeys.EXTRA_ROLE) ?: "STUDENT"

        findViewById<Button>(R.id.btn_login).setOnClickListener {
            login()
        }

        findViewById<ImageView>(R.id.btn_back).setOnClickListener {
            finish()
        }

        findViewById<TextView>(R.id.btn_signup_text).setOnClickListener {
            val intent = Intent(this, ActivitySignUp::class.java)
            intent.putExtra(IntentKeys.EXTRA_ROLE, role)
            startActivity(intent)
        }
    }

    private fun login() {
        val email = findViewById<EditText>(R.id.etEmailLogin).text.toString().trim()
        val password = findViewById<EditText>(R.id.etPasswordLogin).text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Email & password required", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val response = AuthRepository.login(role, email, password)

                UserSession.userId = response.id
                UserSession.role = response.role
                UserSession.userName = response.name
                UserSession.email = response.email
                UserSession.profilePicture = response.profilePicture

                if (response.role == "STUDENT") {
                    ClassroomRepository.fetchAndSetCurrentUser(response.id)
                    startActivity(Intent(this@ActivityLogin, StudentHomePage::class.java))
                } else {
                    startActivity(Intent(this@ActivityLogin, TeacherHomePage::class.java))
                }


                finish()
            } catch (e: Exception) {
                Toast.makeText(this@ActivityLogin, "Invalid credentials", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
