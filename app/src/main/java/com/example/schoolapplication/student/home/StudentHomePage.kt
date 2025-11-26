package com.example.schoolapplication.student.home

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import com.example.schoolapplication.R
import com.example.schoolapplication.student.home.targets.ActivityAllAnnouncements
import com.example.schoolapplication.student.home.targets.ActivityAssessmentPage
import com.example.schoolapplication.student.home.targets.ActivityClassesPage
import com.google.android.material.button.MaterialButton

class StudentHomePage : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_student_homepage)

        val btnClasses = findViewById<MaterialButton>(R.id.btn_classes)
        val btnAssessment = findViewById<MaterialButton>(R.id.btn_assessments)
        val btnOverallGrades = findViewById<MaterialButton>(R.id.btn_overall_grades)

        btnClasses.setOnClickListener {
            val intent = Intent(this, ActivityClassesPage::class.java)
            startActivity(intent)
        }

        btnAssessment.setOnClickListener {
            val intent = Intent(this, ActivityAssessmentPage::class.java)
            startActivity(intent)
        }

        btnOverallGrades.setOnClickListener {
            val intent = Intent(this, ActivityAllAnnouncements::class.java)
            startActivity(intent)
        }
    }



}
