package com.example.schoolapplication.student.home.targets

import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.adapter.AnnouncementAdapter
import com.example.schoolapplication.models.toAnnouncement
import com.example.schoolapplication.repositories.ClassroomRepository
import com.example.schoolapplication.utils.buildAnnouncementList

class ActivityAllAnnouncements : AppCompatActivity() {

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

        // Check if the student is enrolled in any classes
        if (student.classesEnrolled.isEmpty()) {
            Toast.makeText(this, "Student is not enrolled in any classes", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Fetch announcements for all classes the student is enrolled in
        val announcements = student.classesEnrolled.flatMap { classroom ->
            val materialAnnouncements = classroom.materials.map { it.toAnnouncement(classroom) }
            val assessmentAnnouncements = classroom.assessments.map { it.toAnnouncement(classroom) }

            // Debug log to check announcements
            Log.d("ActivityAllAnnouncements", "Classroom: ${classroom.name}, Materials: $materialAnnouncements, Assessments: $assessmentAnnouncements")

            materialAnnouncements + assessmentAnnouncements
        }

        // If no announcements, show a message
        if (announcements.isEmpty()) {
            Toast.makeText(this, "No announcements available", Toast.LENGTH_SHORT).show()
        }

        // Group and sort the announcements
        val announcementListItems = buildAnnouncementList(announcements)
        Log.d("ActivityAllAnnouncements", "Grouped and Sorted Announcements: $announcementListItems")

        // Set up the RecyclerView with the AnnouncementAdapter
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = AnnouncementAdapter(announcementListItems)
    }
}


