package com.example.schoolapplication.student.specific_class.targets

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.adapter.CategoryTotalsAdapter
import com.example.schoolapplication.repositories.ClassroomRepository

class ActivitySpecificClass_Grades : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_specific_class_grades)

        val ivBack = findViewById<ImageView>(R.id.iv_back)
        ivBack.setOnClickListener { finish() }

        val tvTitle = findViewById<TextView>(R.id.tv_title)
        val gradeList = findViewById<RecyclerView>(R.id.gradeList)

        val classroomId = intent.getStringExtra("classId") ?: return

        val screenData = ClassroomRepository.getGradeScreenData(classroomId) ?: return

        tvTitle.text = screenData.className

        gradeList.layoutManager = LinearLayoutManager(this)
        gradeList.adapter = CategoryTotalsAdapter(screenData.categoryTotals)
    }
}
