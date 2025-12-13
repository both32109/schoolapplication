package com.example.schoolapplication.student.specific_class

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
import com.example.schoolapplication.repositories.ClassroomRepository
import com.example.schoolapplication.student.specific_class.targets.ActivitySpecificClass_Announcements
import com.example.schoolapplication.student.specific_class.targets.ActivitySpecificClass_ClassMaterial
import com.example.schoolapplication.student.specific_class.targets.ActivitySpecificClass_Assessments
import com.example.schoolapplication.student.specific_class.targets.ActivitySpecificClass_Grades
import com.google.android.material.button.MaterialButton
import android.widget.Toast
import com.example.schoolapplication.utils.ProfilePictureUtil.setProfilePicture


class ActivitySpecificClass : ComponentActivity() {

    private lateinit var rvUpcomingAssessments: RecyclerView
    private lateinit var assessmentAdapter: AssessmentAdapter
    private lateinit var classroomId: String
    private lateinit var ivBack: ImageView
    private lateinit var ivAssessments: ImageView
    private lateinit var tvNoAssessments: TextView
    private lateinit var tvClassTitle: TextView
    private lateinit var tvTeacherName: TextView
    private lateinit var ivTeacherPfp: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_specific_class)

        classroomId = intent.getStringExtra("classId") ?: return finish()

        rvUpcomingAssessments = findViewById(R.id.rv_upcoming_assessments)
        ivBack = findViewById(R.id.iv_back)
        ivAssessments = findViewById(R.id.iv_assessments)
        tvNoAssessments = findViewById(R.id.tv_no_assessments)
        tvClassTitle = findViewById(R.id.textView)
        tvTeacherName = findViewById(R.id.taught_by_name)
        ivTeacherPfp = findViewById(R.id.profile_image)
        val mbtnClassMaterial: MaterialButton = findViewById(R.id.mbtnClassMaterial)
        val mbtnGrades: MaterialButton = findViewById(R.id.mbtnGrades)
        val mbtnAnnouncements: MaterialButton = findViewById(R.id.mbtnAnnouncements)

        val classroom = ClassroomRepository.getClassroomById(classroomId) ?: return finish()

        val currentTeacher = classroom.teacher
        setProfilePicture(ivTeacherPfp, teacher = currentTeacher) //crashing


        tvClassTitle.text = classroom.name
        tvTeacherName.text = "Taught by ${classroom.teacher.name}"

        ivBack.setOnClickListener { finish() }

        ivAssessments.setOnClickListener {
            val intent = Intent(this, ActivitySpecificClass_Assessments::class.java)
            intent.putExtra("classId", classroomId)
            startActivity(intent)
        }

        mbtnClassMaterial.setOnClickListener {
            val classroom = ClassroomRepository.getClassroomById(classroomId)
            if (classroom != null) {
                val intent = Intent(this, ActivitySpecificClass_ClassMaterial::class.java)
                intent.putExtra("CLASSROOM_ID", classroom.id) // Correctly passing classroom ID
                startActivity(intent)
            } else {
                Toast.makeText(this, "Classroom not found", Toast.LENGTH_SHORT).show()
            }
        }

        mbtnGrades.setOnClickListener {
            val intent = Intent(this, ActivitySpecificClass_Grades::class.java)
            intent.putExtra("classId", classroomId)
            startActivity(intent)
        }

        mbtnAnnouncements.setOnClickListener {
            // Now passing the classroomId
            val intent = Intent(this, ActivitySpecificClass_Announcements::class.java)
            intent.putExtra("classId", classroomId) // Pass the classroomId
            startActivity(intent)
        }

        assessmentAdapter = AssessmentAdapter(mutableListOf()) { classroomObj, assessment ->
            val intent = Intent(this, com.example.schoolapplication.student.assessments.ActivitySpecificAssessment::class.java)
            intent.putExtra("classId", classroomId)
            intent.putExtra("assessmentId", assessment.id)
            startActivity(intent)
        }

        rvUpcomingAssessments.apply {
            layoutManager = LinearLayoutManager(this@ActivitySpecificClass)
            adapter = assessmentAdapter
        }

        loadLatestAssessments()
    }

    override fun onResume() {
        super.onResume()
        loadLatestAssessments()
    }

    private fun loadLatestAssessments() {
        val classroom = ClassroomRepository.getClassroomById(classroomId) ?: return

        // Fetch the latest unsubmitted assessments for the specific classroom
        val latestAssessments = classroom.assessments
            .filter { it.studentSubmission == null }  // Only unsubmitted assessments
            .sortedByDescending { it.dueDate }       // Sort by due date
            .take(5)                                 // Get top 5

        if (latestAssessments.isEmpty()) {
            rvUpcomingAssessments.visibility = View.GONE
            tvNoAssessments.visibility = View.VISIBLE
        } else {
            rvUpcomingAssessments.visibility = View.VISIBLE
            tvNoAssessments.visibility = View.GONE
            assessmentAdapter.updateAssessments(latestAssessments.map { it to classroom }.toMutableList())
        }
    }
}

