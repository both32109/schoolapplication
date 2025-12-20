package com.example.schoolapplication.teacher

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.adapter.AssessmentAdapter
import com.example.schoolapplication.adapter.StudentAssessmentStatusAdapter
import com.example.schoolapplication.repositories.ClassroomRepository
import com.example.schoolapplication.universal.assessments.ActivitySpecificAssessment
import com.example.schoolapplication.utils.IntentKeys
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class ActivityTeacherStudentAssessments : AppCompatActivity() {

    private lateinit var classroomId: String
    private lateinit var studentId: String
    private lateinit var adapter: StudentAssessmentStatusAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_teacher_student_assessments)

        classroomId = intent.getStringExtra(IntentKeys.EXTRA_CLASS_ID) ?: return finish()
        studentId = intent.getStringExtra(IntentKeys.EXTRA_STUDENT_ID) ?: return finish()

        findViewById<ImageView>(R.id.iv_back).setOnClickListener { finish() }

        setupRecycler()
        loadData()
    }

    private fun setupRecycler() {
        adapter = StudentAssessmentStatusAdapter { assessment ->
            startActivity(
                Intent(this, ActivitySpecificAssessment::class.java).apply {
                    putExtra(IntentKeys.EXTRA_CLASS_ID, classroomId)
                    putExtra(IntentKeys.EXTRA_ASSESSMENT_ID, assessment.id)
                    putExtra(IntentKeys.EXTRA_STUDENT_ID, studentId)
                    putExtra(IntentKeys.EXTRA_READ_ONLY, true)
                }
            )
        }

        findViewById<RecyclerView>(R.id.rv_assessments).apply {
            layoutManager = LinearLayoutManager(this@ActivityTeacherStudentAssessments)
            adapter = this@ActivityTeacherStudentAssessments.adapter
        }
    }

    private fun loadData() {
        lifecycleScope.launch {
            val classroom =
                ClassroomRepository.getClassroomById(classroomId)
                    ?: return@launch

            // 👇 Inject studentSubmission for THIS student
            val assessments = classroom.assessments.map { assessment ->
                val submission =
                    assessment.submissions?.firstOrNull {
                        it.studentId == studentId
                    }

                assessment.copy(studentSubmission = submission)
            }.sortedByDescending { it.dueDate }

            adapter.submitList(assessments)
        }
    }
}

