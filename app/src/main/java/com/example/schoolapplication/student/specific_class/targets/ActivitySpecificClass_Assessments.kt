package com.example.schoolapplication.student.specific_class.targets

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.adapter.AssessmentAdapter
import com.example.schoolapplication.models.Classroom
import com.example.schoolapplication.repositories.ClassroomRepository
import com.example.schoolapplication.student.assessments.ActivitySpecificAssessment

class ActivitySpecificClass_Assessments : ComponentActivity() {

    private lateinit var rvAssessments: RecyclerView
    private lateinit var ivBack: ImageView
    private lateinit var adapter: AssessmentAdapter
    private lateinit var classroomId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_specific_class_assessments)

        rvAssessments = findViewById(R.id.rv_assessments)
        ivBack = findViewById(R.id.iv_back)

        classroomId = intent.getStringExtra("classId") ?: return finishWithError("No classroom ID")

        val classroom = ClassroomRepository.getClassroomById(classroomId)
            ?: return finishWithError("Classroom not found")

        adapter = AssessmentAdapter(getClassroomAssessments(classroom).toMutableList()) { classObj, assessment ->
            val intent = Intent(this, ActivitySpecificAssessment::class.java)
            intent.putExtra("classId", classObj?.id)
            intent.putExtra("assessmentId", assessment.id)
            assessmentLauncher.launch(intent)
        }

        rvAssessments.layoutManager = LinearLayoutManager(this)
        rvAssessments.adapter = adapter

        ivBack.setOnClickListener { finish() }
    }

    private val assessmentLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val classroom = ClassroomRepository.getClassroomById(classroomId) ?: return@registerForActivityResult
                adapter.updateAssessments(getClassroomAssessments(classroom))
            }
        }

    override fun onResume() {
        super.onResume()
        val classroom = ClassroomRepository.getClassroomById(classroomId) ?: return
        adapter.updateAssessments(getClassroomAssessments(classroom))
    }

    private fun getClassroomAssessments(classroom: Classroom): List<Pair<com.example.schoolapplication.models.Assessment, Classroom?>> {
        return classroom.assessments
            .map { it to classroom } // show all assessments in this class
    }

    private fun finishWithError(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        finish()
    }
}
