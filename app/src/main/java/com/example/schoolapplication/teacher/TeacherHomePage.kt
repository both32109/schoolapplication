package com.example.schoolapplication.teacher

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.adapter.AssessmentAdapter
import com.example.schoolapplication.models.UserSession
import com.example.schoolapplication.repositories.ClassroomRepository
import com.example.schoolapplication.universal.assessments.ActivitySpecificAssessment
import com.example.schoolapplication.universal.announcements.ActivityAllAnnouncements
import com.example.schoolapplication.universal.classes.ActivityClassesPage
import com.example.schoolapplication.universal.settings.ActivitySettings
import com.example.schoolapplication.utils.IntentKeys
import com.example.schoolapplication.utils.ProfilePictureUtil.setProfilePicture
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class TeacherHomePage : AppCompatActivity() {

    private lateinit var adapter: AssessmentAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_teacher_home_page)

        val ivProfile = findViewById<ImageView>(R.id.profile_image)
        val tvTeacherName = findViewById<TextView>(R.id.tv_teacher_name)
        val tvNoAssessments = findViewById<TextView>(R.id.tv_no_assessments)
        val rvAssessments = findViewById<RecyclerView>(R.id.rv_latest_assessments)

        val teacherId = UserSession.userId
        if (teacherId == null) {
            Toast.makeText(this, "Session expired. Please login again.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        tvTeacherName.text = UserSession.userName ?: "Teacher"
        setProfilePicture(ivProfile, useSessionFallback = true)

        setupButtons()
        setupRecyclerView(rvAssessments)

        lifecycleScope.launch {
            loadLatestAssessments(rvAssessments, tvNoAssessments)
        }
    }


    private fun setupButtons() {

        findViewById<MaterialButton>(R.id.btn_classes)
            .setOnClickListener {
                startActivity(Intent(this, ActivityClassesPage::class.java))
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

            val intent = Intent(this, ActivityAssessmentOverview::class.java).apply {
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
            .getAllAssessmentsForTeacher() // 👈 teacher-specific
            .filter { it.first.dueDate.isAfter(now) }
            .sortedBy { it.first.dueDate }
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

        findViewById<TextView>(R.id.tv_teacher_name).text =
            UserSession.userName ?: "Teacher"

        val ivProfile = findViewById<ImageView>(R.id.profile_image)
        setProfilePicture(ivProfile, useSessionFallback = true)

        if (::adapter.isInitialized) {
            lifecycleScope.launch {
                loadLatestAssessments(
                    findViewById(R.id.rv_latest_assessments),
                    findViewById(R.id.tv_no_assessments)
                )
            }
        }
    }
}
