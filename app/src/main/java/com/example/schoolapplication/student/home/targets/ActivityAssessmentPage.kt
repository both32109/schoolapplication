package com.example.schoolapplication.student.home.targets

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.adapter.ClassesExpandableAdapter
import com.example.schoolapplication.repositories.ClassroomRepository
import com.example.schoolapplication.universal.assessments.ActivitySpecificAssessment
import com.example.schoolapplication.utils.IntentKeys
import kotlinx.coroutines.launch

class ActivityAssessmentPage : ComponentActivity() {

    private lateinit var rvClasses: RecyclerView
    private lateinit var ivBackArrow: ImageView

    private val assessmentLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                loadAndSetupData()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_assessments)

        ivBackArrow = findViewById(R.id.iv_back)
        rvClasses = findViewById(R.id.rv_classes)

        rvClasses.layoutManager = LinearLayoutManager(this)

        loadAndSetupData()

        ivBackArrow.setOnClickListener { finish() }
    }

    private fun loadAndSetupData() {
        lifecycleScope.launch {
            val classesList = ClassroomRepository.getAllClassrooms()

            rvClasses.adapter =
                ClassesExpandableAdapter(classesList) { classroom, assessment ->

                    // 🔑 CHECK BEFORE ANYTHING
                    lifecycleScope.launch {
                        val unsubmitted =
                            ClassroomRepository.getUnsubmittedAssessments(classroom.id)

                        if (unsubmitted.isEmpty()) {
                            Toast.makeText(
                                this@ActivityAssessmentPage,
                                "No new assessments",
                                Toast.LENGTH_SHORT
                            ).show()
                            return@launch
                        }

                        // ✅ Normal navigation
                        val intent =
                            Intent(
                                this@ActivityAssessmentPage,
                                ActivitySpecificAssessment::class.java
                            )
                        intent.putExtra(IntentKeys.EXTRA_CLASS_ID, classroom.id)
                        intent.putExtra(
                            IntentKeys.EXTRA_ASSESSMENT_ID,
                            assessment.id
                        )
                        assessmentLauncher.launch(intent)
                    }
                }
        }
    }
}
