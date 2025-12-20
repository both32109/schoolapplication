package com.example.schoolapplication.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.schoolapplication.R
import com.example.schoolapplication.utils.IntentKeys

class ActivityWelcome : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_welcome)

        findViewById<Button>(R.id.btn_student_login).setOnClickListener {
            openLogin("STUDENT")
        }

        findViewById<Button>(R.id.btn_teacher_login).setOnClickListener {
            openLogin("TEACHER")
        }

        findViewById<TextView>(R.id.btn_signup_text).setOnClickListener {
            startActivity(Intent(this, ActivitySignUp::class.java))
        }
    }

    private fun openLogin(role: String) {
        val intent = Intent(this, ActivityLogin::class.java)
        intent.putExtra(IntentKeys.EXTRA_ROLE, role)
        startActivity(intent)
    }
}



