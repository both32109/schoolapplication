package com.example.schoolapplication.teacher

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.adapter.CategoryTotalsAdapter
import com.example.schoolapplication.repositories.ClassroomRepository
import com.example.schoolapplication.utils.IntentKeys
import com.example.schoolapplication.utils.calculateCategoryTotals
import com.example.schoolapplication.utils.mapAssessmentsForStudent
import kotlinx.coroutines.launch

class ActivityTeacherStudentGrades : AppCompatActivity() {

    private lateinit var classroomId: String
    private lateinit var studentId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_specific_class_grades)

        classroomId =
            intent.getStringExtra(IntentKeys.EXTRA_CLASS_ID) ?: return finish()

        studentId =
            intent.getStringExtra(IntentKeys.EXTRA_STUDENT_ID) ?: return finish()

        findViewById<ImageView>(R.id.iv_back).setOnClickListener { finish() }

        loadGrades()
    }


    private fun loadGrades() {
        lifecycleScope.launch {

            val classroom =
                ClassroomRepository.getClassroomById(classroomId)
                    ?: return@launch

            val mappedAssessments =
                mapAssessmentsForStudent(
                    classroom.assessments,
                    studentId
                )

            val categoryTotals =
                calculateCategoryTotals(mappedAssessments)

            findViewById<TextView>(R.id.tv_title).text = "Student Grades"

            val rv = findViewById<RecyclerView>(R.id.gradeList)
            rv.layoutManager = LinearLayoutManager(this@ActivityTeacherStudentGrades)
            rv.adapter = CategoryTotalsAdapter(categoryTotals)
        }
    }


}
