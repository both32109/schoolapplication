package com.example.schoolapplication.student.specific_class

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
import com.example.schoolapplication.universal.announcements.ActivitySpecificClass_Announcements
import com.example.schoolapplication.universal.assessments.ActivitySpecificAssessment
import com.example.schoolapplication.repositories.ClassroomRepository
import com.example.schoolapplication.universal.assessments.ActivitySpecificClass_Assessments
import com.example.schoolapplication.universal.classmaterials.ActivitySpecificClass_ClassMaterial
import com.example.schoolapplication.universal.grades.ActivitySpecificClass_Grades
import com.example.schoolapplication.utils.IntentKeys
import com.example.schoolapplication.utils.ProfilePictureUtil.setProfilePicture
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class ActivitySpecificClassStudent : ComponentActivity() {

    private lateinit var classroomId: String
    private lateinit var assessmentAdapter: AssessmentAdapter
    private lateinit var rvUpcomingAssessments: RecyclerView
    private lateinit var tvNoAssessments: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_specific_class_student)

        classroomId = intent.getStringExtra(IntentKeys.EXTRA_CLASS_ID)
            ?: run {
                Toast.makeText(this, "Missing classroom ID", Toast.LENGTH_SHORT).show()
                finish()
                return
            }

        rvUpcomingAssessments = findViewById(R.id.rv_upcoming_assessments)
        tvNoAssessments = findViewById(R.id.tv_no_assessments)

        setupRecyclerView()
        setupButtons()

        loadClassroom()
        loadAssessments()
    }

    override fun onResume() {
        super.onResume()
        loadAssessments()
    }


    private fun setupButtons() {
        findViewById<ImageView>(R.id.iv_back).setOnClickListener { finish() }

        findViewById<MaterialButton>(R.id.mbtnClassMaterial).setOnClickListener {
            startActivity(
                Intent(this, ActivitySpecificClass_ClassMaterial::class.java)
                    .putExtra(IntentKeys.EXTRA_CLASS_ID, classroomId)
            )
        }

        findViewById<MaterialButton>(R.id.mbtnGrades).setOnClickListener {
            startActivity(
                Intent(this, ActivitySpecificClass_Grades::class.java)
                    .putExtra(IntentKeys.EXTRA_CLASS_ID, classroomId)
            )
        }

        findViewById<MaterialButton>(R.id.mbtnAnnouncements).setOnClickListener {
            startActivity(
                Intent(this, ActivitySpecificClass_Announcements::class.java)
                    .putExtra(IntentKeys.EXTRA_CLASS_ID, classroomId)
            )
        }

        findViewById<ImageView>(R.id.iv_assessments).setOnClickListener {
            startActivity(
                Intent(this, ActivitySpecificClass_Assessments::class.java)
                    .putExtra(IntentKeys.EXTRA_CLASS_ID, classroomId)
            )
        }
    }

    private fun setupRecyclerView() {
        assessmentAdapter = AssessmentAdapter(mutableListOf()) { _, assessment ->
            startActivity(
                Intent(this, ActivitySpecificAssessment::class.java)
                    .putExtra(IntentKeys.EXTRA_CLASS_ID, classroomId)
                    .putExtra(IntentKeys.EXTRA_ASSESSMENT_ID, assessment.id)
            )
        }

        rvUpcomingAssessments.layoutManager = LinearLayoutManager(this)
        rvUpcomingAssessments.adapter = assessmentAdapter
    }

    private fun loadClassroom() {
        lifecycleScope.launch {
            val classroom = ClassroomRepository.getClassroomById(classroomId)
            if (classroom == null) {
                Toast.makeText(this@ActivitySpecificClassStudent, "Classroom not found", Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }

            findViewById<TextView>(R.id.textView).text = classroom.name
            findViewById<TextView>(R.id.taught_by_name).text = "Taught by ${classroom.teacher?.name}"
            setProfilePicture(findViewById(R.id.profile_image), teacher = classroom.teacher)
        }
    }

    private fun loadAssessments() {
        lifecycleScope.launch {
            val assessments =
                ClassroomRepository.getStudentAssessmentPreview(classroomId)


            if (assessments.isEmpty()) {
                tvNoAssessments.visibility = View.VISIBLE
                rvUpcomingAssessments.visibility = View.GONE
            } else {
                tvNoAssessments.visibility = View.GONE
                rvUpcomingAssessments.visibility = View.VISIBLE
                val classroom = ClassroomRepository.getClassroomById(classroomId)!!
                assessmentAdapter.updateAssessments(
                    assessments.map { it to classroom }.toMutableList()
                )
            }
        }
    }
}
