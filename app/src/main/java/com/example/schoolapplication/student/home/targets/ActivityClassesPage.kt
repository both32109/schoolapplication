package com.example.schoolapplication.student.home.targets

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.adapter.ClassesAdapter
import com.example.schoolapplication.models.Classroom
import com.example.schoolapplication.repositories.ClassroomRepository
import com.example.schoolapplication.student.specific_class.ActivitySpecificClass

class ActivityClassesPage : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_classes)

        // Back button
        findViewById<ImageView>(R.id.iv_back).setOnClickListener { finish() }

        // RecyclerView setup
        val rvClasses = findViewById<RecyclerView>(R.id.rv_classes)
        rvClasses.layoutManager = LinearLayoutManager(this)

        val classesList: List<Classroom> = ClassroomRepository.getAllClassrooms()

        rvClasses.adapter = ClassesAdapter(classesList) { selectedClass ->
            val intent = Intent(this, ActivitySpecificClass::class.java)
            intent.putExtra("classId", selectedClass.id)
            intent.putExtra("className", selectedClass.name)
            intent.putExtra("teacherName", selectedClass.teacher.name)
            startActivity(intent)
        }


    }
}
