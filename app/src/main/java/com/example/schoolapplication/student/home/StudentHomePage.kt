package com.example.schoolapplication.student.home

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.adapter.AssessmentAdapter
import com.example.schoolapplication.models.Assessment
import com.example.schoolapplication.models.Classroom
import com.example.schoolapplication.repositories.ClassroomRepository
import com.example.schoolapplication.repositories.ClassroomRepository.getCurrentStudent
import com.example.schoolapplication.student.assessments.ActivitySpecificAssessment
import com.example.schoolapplication.student.home.targets.ActivityAllAnnouncements
import com.example.schoolapplication.student.home.targets.ActivityAssessmentPage
import com.example.schoolapplication.student.home.targets.ActivityClassesPage
import com.example.schoolapplication.utils.ProfilePictureUtil.setProfilePicture
import com.google.android.material.button.MaterialButton

class StudentHomePage : ComponentActivity() {

    private lateinit var rvLatestAssessments: RecyclerView
    private lateinit var adapter: AssessmentAdapter
    private lateinit var ivStudentPfp: ImageView  // Profile Picture for Student
    private lateinit var tvNoAssessments: TextView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_student_homepage)

        ClassroomRepository.populateMockData()

        ivStudentPfp = findViewById(R.id.profile_image)  // Get the ImageView
        tvNoAssessments = findViewById(R.id.tv_no_assessments)

// Assuming you have a method to get the current student
        val currentStudent = getCurrentStudent()  // Method to get the current student
        setProfilePicture(ivStudentPfp, currentStudent)


        // Buttons
        findViewById<MaterialButton>(R.id.btn_classes).setOnClickListener {
            startActivity(Intent(this, ActivityClassesPage::class.java))
        }
        findViewById<MaterialButton>(R.id.btn_assessments).setOnClickListener {
            startActivity(Intent(this, ActivityAssessmentPage::class.java))
        }
        findViewById<MaterialButton>(R.id.btn_announcements).setOnClickListener {
            startActivity(Intent(this, ActivityAllAnnouncements::class.java))
        }

        // RecyclerView setup
        rvLatestAssessments = findViewById(R.id.rv_upcoming_assessments)
        rvLatestAssessments.layoutManager = LinearLayoutManager(this)
        adapter = AssessmentAdapter(mutableListOf()) { classroom, assessment ->
            val intent = Intent(this, ActivitySpecificAssessment::class.java)
            intent.putExtra("classId", classroom?.id)
            intent.putExtra("assessmentId", assessment.id)
            startActivity(intent)
        }
        rvLatestAssessments.adapter = adapter

        // Initial data load
        loadLatestAssessments()

    }

    override fun onResume() {
        super.onResume()
        loadLatestAssessments()
    }

    private fun loadLatestAssessments() {
        val latestAssessments = getLatestUnsubmittedAssessments()

        if (latestAssessments.isEmpty()) {
            rvLatestAssessments.visibility = View.GONE
            tvNoAssessments.visibility = View.VISIBLE
        } else {
            rvLatestAssessments.visibility = View.VISIBLE
            tvNoAssessments.visibility = View.GONE
            adapter.updateAssessments(latestAssessments.toMutableList())
        }
    }

    private fun getLatestUnsubmittedAssessments(): List<Pair<Assessment, Classroom?>> {
        return ClassroomRepository.getAllClassrooms()
            .flatMap { classroom ->
                classroom.assessments
                    .filter { it.studentSubmission == null }  // Only unsubmitted
                    .map { it to classroom }
            }
            .sortedByDescending { it.first.dueDate }       // Sort by due date
            .take(5)                                       // Top 5
    }
}
