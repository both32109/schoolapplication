package com.example.schoolapplication.student.home

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.adapter.AssessmentAdapter
import com.example.schoolapplication.universal.announcements.ActivityAllAnnouncements
import com.example.schoolapplication.models.user.UserSession
import com.example.schoolapplication.repositories.ClassroomRepository
import com.example.schoolapplication.universal.assessments.ActivitySpecificAssessment
import com.example.schoolapplication.student.home.targets.*
import com.example.schoolapplication.universal.classes.ActivityClassesPage
import com.example.schoolapplication.universal.settings.ActivitySettings
import com.example.schoolapplication.utils.IntentKeys
import com.example.schoolapplication.utils.ProfilePictureUtil.setProfilePicture
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class StudentHomePage : ComponentActivity() {

    private lateinit var adapter: AssessmentAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_student_homepage)

        val ivProfile = findViewById<ImageView>(R.id.profile_image)
        val tvNoAssessments = findViewById<TextView>(R.id.tv_no_assessments)
        val rvLatestAssessments = findViewById<RecyclerView>(R.id.rv_upcoming_assessments)
        val tvStudentName = findViewById<TextView>(R.id.student_name)


        val studentId = UserSession.userId
        if (studentId == null) {
            Toast.makeText(this, "Session expired. Please login again.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        lifecycleScope.launch {
            val studentId = UserSession.userId

            if (studentId == null) {
                Toast.makeText(this@StudentHomePage, "Session expired. Please log in again.", Toast.LENGTH_LONG).show()
                finish()
                return@launch
            }

            val student = ClassroomRepository.fetchAndSetCurrentUser(studentId)

            tvStudentName.text = student?.name
            setProfilePicture(ivProfile, student = student)
            setupButtons()
            setupRecyclerView(rvLatestAssessments)
            loadLatestAssessments(rvLatestAssessments, tvNoAssessments)
        }
    }

    private fun setupButtons() {
        findViewById<MaterialButton>(R.id.btn_classes)
            .setOnClickListener {
                startActivity(Intent(this, ActivityClassesPage::class.java))
            }

        findViewById<MaterialButton>(R.id.btn_assessments)
            .setOnClickListener {
                startActivity(Intent(this, ActivityAssessmentPage::class.java))
            }

        findViewById<MaterialButton>(R.id.btn_announcements)
            .setOnClickListener {
                startActivity(Intent(this, ActivityAllAnnouncements::class.java))
            }

        findViewById<ImageView>(R.id.profile_image)
            .setOnClickListener {
                startActivity(Intent(this, ActivitySettings::class.java))
            }
    }

    private fun setupRecyclerView(rv: RecyclerView) {
        adapter = AssessmentAdapter(mutableListOf()) { classroom, assessment ->

            if (classroom == null) {
                Toast.makeText(this, "Classroom not found", Toast.LENGTH_SHORT).show()
                return@AssessmentAdapter
            }

            val intent = Intent(this, ActivitySpecificAssessment::class.java).apply {
                putExtra(IntentKeys.EXTRA_CLASS_ID, classroom.id)
                putExtra(IntentKeys.EXTRA_ASSESSMENT_ID, assessment.id)
            }
            startActivity(intent)
        }

        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter
    }

    private suspend fun loadLatestAssessments(
        rv: RecyclerView,
        emptyView: TextView
    ) {
        val now = LocalDateTime.now()

        val latestAssessments = ClassroomRepository
            .getAllUnsubmittedAssessments()
            .filter { it.first.dueDate.isAfter(now) } // ✅ REMOVE past-due
            .sortedBy { it.first.dueDate }            // soonest first
            .take(5)

        if (latestAssessments.isEmpty()) {
            rv.visibility = View.GONE
            emptyView.visibility = View.VISIBLE
        } else {
            rv.visibility = View.VISIBLE
            emptyView.visibility = View.GONE
            adapter.updateAssessments(latestAssessments.toMutableList())
        }
    }

    override fun onResume() {
        super.onResume()

        findViewById<TextView>(R.id.student_name).text =
            UserSession.userName ?: "Student"

        val ivProfile = findViewById<ImageView>(R.id.profile_image)
        val student = ClassroomRepository.getCurrentStudent()
        setProfilePicture(ivProfile, student = student)

        if (::adapter.isInitialized) {
            lifecycleScope.launch {
                loadLatestAssessments(
                    findViewById(R.id.rv_upcoming_assessments),
                    findViewById(R.id.tv_no_assessments)
                )
            }
        }
    }
}
