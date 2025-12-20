package com.example.schoolapplication.teacher

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.adapter.AssessmentAdapter
import com.example.schoolapplication.repositories.ClassroomRepository
import com.example.schoolapplication.universal.announcements.ActivitySpecificClass_Announcements
import com.example.schoolapplication.universal.assessments.ActivitySpecificClass_Assessments
import com.example.schoolapplication.universal.classmaterials.ActivitySpecificClass_ClassMaterial
import com.example.schoolapplication.universal.grades.ActivitySpecificClass_Grades
import com.example.schoolapplication.utils.IntentKeys
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class ActivitySpecificClassTeacher : ComponentActivity() {

    private lateinit var classroomId: String
    private lateinit var assessmentAdapter: AssessmentAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_specific_class_teacher)

        classroomId = intent.getStringExtra(IntentKeys.EXTRA_CLASS_ID)
            ?: return finish()

        val rv = findViewById<RecyclerView>(R.id.rv_upcoming_assessments)
        rv.layoutManager = LinearLayoutManager(this)

        assessmentAdapter = AssessmentAdapter(mutableListOf()) { classroom, assessment ->
            if (classroom == null) return@AssessmentAdapter

            startActivity(
                Intent(this, ActivityAssessmentOverview::class.java).apply {
                    putExtra(IntentKeys.EXTRA_CLASS_ID, classroom.id)
                    putExtra(IntentKeys.EXTRA_ASSESSMENT_ID, assessment.id)
                }
            )
        }

        rv.adapter = assessmentAdapter

        setupButtons()
        loadClassroom()
    }


    private fun setupButtons() {
        findViewById<ImageView>(R.id.iv_back).setOnClickListener { finish() }

        findViewById<MaterialButton>(R.id.mbtnClassMaterial).setOnClickListener {
            startActivity(
                Intent(this, ActivitySpecificClass_ClassMaterial::class.java)
                    .putExtra(IntentKeys.EXTRA_CLASS_ID, classroomId)
            )
        }

        findViewById<MaterialButton>(R.id.mbtnStudents).setOnClickListener {
            startActivity(
                Intent(this, ActivityTeacherStudentList::class.java)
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
    private fun loadClassroom() {
        lifecycleScope.launch {
            val classroom = ClassroomRepository.getClassroomById(classroomId) ?: return@launch
            findViewById<TextView>(R.id.textView).text = classroom.name
        }
    }

    override fun onResume() {
        super.onResume()
        loadAssessments()
    }

    private fun loadAssessments() {
        lifecycleScope.launch {
            val classroom = ClassroomRepository.getClassroomById(classroomId)
                ?: return@launch

            val assessments = ClassroomRepository
                .getAssessments(classroomId)
                .sortedByDescending { it.dueDate }
                .take(5)

            assessmentAdapter.updateAssessments(
                assessments.map { it to classroom }.toMutableList()
            )
        }
    }

}
