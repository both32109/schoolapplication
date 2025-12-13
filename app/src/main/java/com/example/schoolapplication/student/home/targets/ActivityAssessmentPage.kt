package com.example.schoolapplication.student.home.targets

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.adapter.ClassesExpandableAdapter
import com.example.schoolapplication.repositories.ClassroomRepository
import com.example.schoolapplication.student.assessments.ActivitySpecificAssessment

class ActivityAssessmentPage : ComponentActivity() {

    private lateinit var rvClasses: RecyclerView
    private lateinit var ivBackArrow: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_assessments)

        ivBackArrow = findViewById(R.id.iv_back)
        rvClasses = findViewById(R.id.rv_classes)

        rvClasses.layoutManager = LinearLayoutManager(this)

        val classesList = ClassroomRepository.getAllClassrooms()

        val launcher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                rvClasses.adapter?.notifyDataSetChanged()
            }
        }

        rvClasses.adapter = ClassesExpandableAdapter(classesList) { classroom, assessment ->
            val intent = Intent(this, ActivitySpecificAssessment::class.java)
            intent.putExtra("classId", classroom.id)
            intent.putExtra("assessmentId", assessment.id)
            launcher.launch(intent)
        }

        ivBackArrow.setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        rvClasses.adapter?.notifyDataSetChanged()
    }
}
