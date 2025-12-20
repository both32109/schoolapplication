package com.example.schoolapplication.universal.grades

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.adapter.CategoryTotalsAdapter
import com.example.schoolapplication.repositories.ClassroomRepository
import com.example.schoolapplication.utils.IntentKeys
import com.example.schoolapplication.utils.calculateCategoryTotals
import kotlinx.coroutines.launch

class ActivitySpecificClass_Grades : AppCompatActivity() {

    private lateinit var tvTitle: TextView
    private lateinit var gradeList: RecyclerView
    private lateinit var classroomId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_specific_class_grades)

        val ivBack = findViewById<ImageView>(R.id.iv_back)
        ivBack.setOnClickListener { finish() }

        tvTitle = findViewById(R.id.tv_title)
        gradeList = findViewById(R.id.gradeList)

        classroomId = intent.getStringExtra(IntentKeys.EXTRA_CLASS_ID) ?: return

        loadGrades()
    }

    private fun loadGrades() {
        lifecycleScope.launch {
            val classroom = ClassroomRepository.getClassroomById(classroomId)
            if (classroom == null) {
                Toast.makeText(this@ActivitySpecificClass_Grades, "Classroom not found", Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }

            val assessments = ClassroomRepository.getAssessments(classroomId)
            val categoryTotals = calculateCategoryTotals(assessments)

            tvTitle.text = classroom.name
            gradeList.layoutManager = LinearLayoutManager(this@ActivitySpecificClass_Grades)
            gradeList.adapter = CategoryTotalsAdapter(categoryTotals)
        }
    }
}