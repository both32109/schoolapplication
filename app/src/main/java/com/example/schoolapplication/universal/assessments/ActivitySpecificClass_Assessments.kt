package com.example.schoolapplication.universal.assessments

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.adapter.AssessmentAdapter
import com.example.schoolapplication.models.assessments.Assessment
import com.example.schoolapplication.models.user.UserSession
import com.example.schoolapplication.repositories.ClassroomRepository
import com.example.schoolapplication.teacher.ActivityAssessmentOverview
import com.example.schoolapplication.teacher.ActivityCreateAssessment
import com.example.schoolapplication.utils.IntentKeys
import kotlinx.coroutines.launch

class ActivitySpecificClass_Assessments : ComponentActivity() {

    private lateinit var rvAssessments: RecyclerView
    private lateinit var ivBack: ImageView
    private lateinit var adapter: AssessmentAdapter
    private lateinit var classroomId: String
    private lateinit var fabAdd: View


    private val assessmentLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode != RESULT_OK) return@registerForActivityResult

            val updated =
                result.data?.getSerializableExtra(
                    IntentKeys.EXTRA_UPDATED_ASSESSMENT
                ) as? Assessment
                    ?: return@registerForActivityResult


            adapter.updateAssessment(updated)
        }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_specific_class_assessments)

        rvAssessments = findViewById(R.id.rv_assessments)
        ivBack = findViewById(R.id.iv_back)
        fabAdd = findViewById(R.id.fab_add_assessment)

        classroomId = intent.getStringExtra(IntentKeys.EXTRA_CLASS_ID)
            ?: run {
                Toast.makeText(this, "Invalid classroom ID", Toast.LENGTH_SHORT).show()
                finish()
                return
            }

        // Show FAB only for teacher
        if (UserSession.role == "TEACHER") {
            fabAdd.visibility = View.VISIBLE

            fabAdd.setOnClickListener {
                createAssessmentLauncher.launch(
                    Intent(this, ActivityCreateAssessment::class.java).apply {
                        putExtra(IntentKeys.EXTRA_CLASS_ID, classroomId)
                    }
                )
            }


            rvAssessments.addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                    if (dy > 0) fabAdd.visibility = View.GONE
                    else fabAdd.visibility = View.VISIBLE
                }
            })

        } else {
            fabAdd.visibility = View.GONE
        }

        setupRecyclerView()
        loadAssessments()

        ivBack.setOnClickListener { finish() }
    }

    private val createAssessmentLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                loadAssessments()
            }
        }

    private fun setupRecyclerView() {
        adapter = AssessmentAdapter(mutableListOf()) { classroom, assessment ->
            if (classroom == null) return@AssessmentAdapter

            val intent = when (UserSession.role) {

                "STUDENT" -> {
                    Intent(this, ActivitySpecificAssessment::class.java).apply {
                        putExtra(IntentKeys.EXTRA_CLASS_ID, classroom.id)
                        putExtra(IntentKeys.EXTRA_ASSESSMENT_ID, assessment.id)
                    }
                }

                "TEACHER" -> {
                    Intent(this, ActivityAssessmentOverview::class.java).apply {
                        putExtra(IntentKeys.EXTRA_CLASS_ID, classroom.id)
                        putExtra(IntentKeys.EXTRA_ASSESSMENT_ID, assessment.id)
                    }
                }

                else -> return@AssessmentAdapter
            }

            assessmentLauncher.launch(intent)
        }

        rvAssessments.layoutManager = LinearLayoutManager(this)
        rvAssessments.adapter = adapter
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
                .sortedByDescending { it.dueDate }   // ✅ newest at top

            adapter.updateAssessments(
                assessments.map { it to classroom }.toMutableList()
            )

        }
    }
}