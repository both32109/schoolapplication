package com.example.schoolapplication.student.targets

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import com.example.schoolapplication.R
import com.example.schoolapplication.student.targets.entrypoints.ActivitySpecificClass_Announcements
import com.example.schoolapplication.student.targets.entrypoints.ActivitySpecificClass_Assessments
import com.example.schoolapplication.student.targets.entrypoints.ActivitySpecificClass_ClassMaterial
import com.example.schoolapplication.student.targets.entrypoints.ActivitySpecificClass_Grades
import com.google.android.material.button.MaterialButton

class ActivitySpecificClass : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_specific_class)

        val btnClassMaterial = findViewById<MaterialButton>(R.id.mbtnClassMaterial)
        val btnGrades = findViewById<MaterialButton>(R.id.mbtnGrades)
        val btnAnnouncements = findViewById<MaterialButton>(R.id.mbtnAnnouncements)
        val btnBack = findViewById<ImageView>(R.id.iv_back)
        val btnAssessments = findViewById<ImageView>(R.id.iv_assessments)

        btnClassMaterial.setOnClickListener {
            val intent = Intent(this, ActivitySpecificClass_ClassMaterial::class.java)
            startActivity(intent)
        }

        btnGrades.setOnClickListener {
            val intent = Intent(this, ActivitySpecificClass_Grades::class.java)
            startActivity(intent)
        }

        btnAnnouncements.setOnClickListener {
            val intent = Intent(this, ActivitySpecificClass_Announcements::class.java)
            startActivity(intent)
        }

        btnAssessments.setOnClickListener {
            val intent = Intent(this, ActivitySpecificClass_Assessments::class.java)
            startActivity(intent)
        }

        btnBack.setOnClickListener { view -> finish() }
    }
}