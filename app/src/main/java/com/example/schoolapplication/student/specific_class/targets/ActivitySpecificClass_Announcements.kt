package com.example.schoolapplication.student.specific_class.targets

import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.models.toAnnouncement
import com.example.schoolapplication.adapter.AnnouncementAdapter
import com.example.schoolapplication.utils.buildAnnouncementList
import com.example.schoolapplication.repositories.ClassroomRepository

class ActivitySpecificClass_Announcements : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_announcements)

        val back = findViewById<ImageView>(R.id.iv_back)
        val rv = findViewById<RecyclerView>(R.id.rv_announcements)

        back.setOnClickListener { finish() }

        // Fetch the current student from ClassroomRepository
        val student = ClassroomRepository.getCurrentStudent()

        if (student == null) {
            Toast.makeText(this, "Student data not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Get classroomId from Intent
        val classroomId = intent.getStringExtra("classId") ?: return finishWithError("Classroom ID is missing")

        // Fetch classroom data from repository
        val classroom = ClassroomRepository.getClassroomById(classroomId)

        if (classroom == null) {
            return finishWithError("Classroom not found")
        }

        // Generating announcements from materials and assessments
        val announcements = (classroom.materials?.map { it.toAnnouncement(classroom) } ?: emptyList()) +
                (classroom.assessments?.map { it.toAnnouncement(classroom) } ?: emptyList())

        if (announcements.isEmpty()) {
            Toast.makeText(this, "No announcements available", Toast.LENGTH_SHORT).show()
        }

        // Group announcements by type
        val grouped = buildAnnouncementList(announcements)

        // Setup RecyclerView with the adapter
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = AnnouncementAdapter(grouped)
    }

    // Helper function to finish activity with an error message
    private fun finishWithError(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        finish()
    }
}


