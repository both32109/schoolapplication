package com.example.schoolapplication.student.targets.entrypoints

import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.model.Classroom
import com.example.schoolapplication.model.toAnnouncement
import com.example.schoolapplication.ui.announcements.AnnouncementAdapter
import com.example.schoolapplication.utils.buildAnnouncementList

class ActivitySpecificClass_Announcements : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_announcements)

        val back = findViewById<ImageView>(R.id.iv_back)
        val rv = findViewById<RecyclerView>(R.id.rv_announcements)

        back.setOnClickListener { finish() }

        val classroom = intent.getSerializableExtra("classroom") as Classroom

        val announcements = classroom.materials.map { it.toAnnouncement(classroom) } +
                classroom.assessments.map { it.toAnnouncement(classroom) }

        val grouped = buildAnnouncementList(announcements)

        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = AnnouncementAdapter(grouped)
    }
}