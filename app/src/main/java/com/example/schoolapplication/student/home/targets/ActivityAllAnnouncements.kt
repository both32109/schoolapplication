package com.example.schoolapplication.student.home.targets

import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.model.Student
import com.example.schoolapplication.model.toAnnouncement
import com.example.schoolapplication.ui.announcements.AnnouncementAdapter
import com.example.schoolapplication.utils.buildAnnouncementList

class ActivityAllAnnouncements : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_announcements)

        val back = findViewById<ImageView>(R.id.iv_back)
        val rv = findViewById<RecyclerView>(R.id.rv_announcements)

        back.setOnClickListener { finish() }

        val student = intent.getSerializableExtra("student") as Student

        val announcements = student.classesEnrolled.flatMap { c ->
            c.materials.map { it.toAnnouncement(c) } +
                    c.assessments.map { it.toAnnouncement(c) }
        }

        val grouped = buildAnnouncementList(announcements)

        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = AnnouncementAdapter(grouped)
    }
}
