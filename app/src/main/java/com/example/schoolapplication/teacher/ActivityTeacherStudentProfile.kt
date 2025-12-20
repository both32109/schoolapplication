package com.example.schoolapplication.teacher

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.schoolapplication.R
import com.example.schoolapplication.models.Assessment
import com.example.schoolapplication.repositories.ClassroomRepository
import com.example.schoolapplication.universal.grades.ActivitySpecificClass_Grades
import com.example.schoolapplication.utils.IntentKeys
import com.example.schoolapplication.utils.ProfilePictureUtil.setProfilePicture
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class ActivityTeacherStudentProfile : AppCompatActivity() {

    private lateinit var classroomId: String
    private lateinit var studentId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_teacher_student_profile)

        classroomId =
            intent.getStringExtra(IntentKeys.EXTRA_CLASS_ID)
                ?: return finish()

        studentId =
            intent.getStringExtra(IntentKeys.EXTRA_STUDENT_ID)
                ?: return finish()

        findViewById<ImageView>(R.id.iv_back).setOnClickListener { finish() }

        loadData()
    }

    private fun loadData() {
        lifecycleScope.launch {
            val classroom =
                ClassroomRepository.getClassroomById(classroomId)
                    ?: return@launch finishWithError()

            val student =
                classroom.students.firstOrNull { it.id == studentId }
                    ?: return@launch finishWithError()

            // ---- HEADER ----
            findViewById<TextView>(R.id.tv_student_name).text = student.name
            findViewById<TextView>(R.id.tv_student_email).text = student.email
            findViewById<TextView>(R.id.tv_class_name).text =
                "Class: ${classroom.name}"

            setProfilePicture(
                imageView = findViewById(R.id.iv_profile),
                student = student
            )

            // ---- STATUS COUNTS ----
            val now = LocalDateTime.now()

            var submitted = 0
            var failed = 0
            var unsubmitted = 0

            classroom.assessments.forEach { assessment ->
                val submission =
                    assessment.submissions?.firstOrNull {
                        it.studentId == studentId
                    }

                when {
                    submission != null ->
                        submitted++

                    assessment.dueDate.isBefore(now) ->
                        failed++

                    else ->
                        unsubmitted++
                }
            }

            findViewById<TextView>(R.id.tv_submitted_count).text =
                submitted.toString()

            findViewById<TextView>(R.id.tv_failed_count).text =
                failed.toString()

            findViewById<TextView>(R.id.tv_unsubmitted_count).text =
                unsubmitted.toString()

            // ---- BUTTONS ----
            setupButtons(classroom.assessments)
        }
    }

    private fun setupButtons(assessments: List<Assessment>) {

        findViewById<MaterialButton>(R.id.btn_assessments)
            .setOnClickListener {
                startActivity(
                    Intent(
                        this,
                        ActivityTeacherStudentAssessments::class.java
                    ).apply {
                        putExtra(IntentKeys.EXTRA_CLASS_ID, classroomId)
                        putExtra(IntentKeys.EXTRA_STUDENT_ID, studentId)
                    }
                )
            }

        findViewById<MaterialButton>(R.id.btn_grades)
            .setOnClickListener {
                startActivity(
                    Intent(
                        this,
                        ActivityTeacherStudentGrades::class.java
                    ).apply {
                        putExtra(IntentKeys.EXTRA_CLASS_ID, classroomId)
                        putExtra(IntentKeys.EXTRA_STUDENT_ID, studentId)
                    }
                )
            }

    }

    private fun finishWithError() {
        Toast.makeText(this, "Failed to load student", Toast.LENGTH_SHORT).show()
        finish()
    }
}
