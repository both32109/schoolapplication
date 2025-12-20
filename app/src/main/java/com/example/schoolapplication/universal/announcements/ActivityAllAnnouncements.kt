package com.example.schoolapplication.universal.announcements

import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.adapter.AnnouncementAdapter
import com.example.schoolapplication.repositories.ClassroomRepository
import com.example.schoolapplication.utils.AnnouncementReadStore
import com.example.schoolapplication.utils.buildAnnouncementList
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import kotlinx.coroutines.launch

class ActivityAllAnnouncements : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_announcements)

        val back = findViewById<ImageView>(R.id.iv_back)
        val rv = findViewById<RecyclerView>(R.id.rv_announcements)
        back.setOnClickListener { finish() }

        val fab = findViewById<ExtendedFloatingActionButton>(R.id.fab_mark_all_read)


        lifecycleScope.launch {
            val announcements = ClassroomRepository.getAllAnnouncements()

            val readIds = AnnouncementReadStore.getReadIds(
                this@ActivityAllAnnouncements
            )



            announcements.forEach {
                it.isRead = readIds.contains(it.id)
            }

            val items = buildAnnouncementList(
                announcements.sortedByDescending { it.time }
            )

            rv.layoutManager = LinearLayoutManager(this@ActivityAllAnnouncements)
            val adapter = AnnouncementAdapter(items)
            rv.adapter = adapter

            fab.isVisible = announcements.any { !it.isRead }

            fab.setOnClickListener {
                val allIds = announcements.map { it.id }

                AnnouncementReadStore.markAllAsRead(
                    this@ActivityAllAnnouncements,
                    allIds
                )



                announcements.forEach { it.isRead = true }

                val newItems = buildAnnouncementList(
                    announcements.sortedByDescending { it.time }
                )

                rv.adapter = AnnouncementAdapter(newItems)
                fab.isVisible = false
            }
            rv.addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                    if (dy > 0) fab.shrink() else fab.extend()
                }
            })


        }
    }
}
