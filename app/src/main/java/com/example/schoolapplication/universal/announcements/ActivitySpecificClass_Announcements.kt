package com.example.schoolapplication.universal.announcements

import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.adapter.AnnouncementAdapter
import com.example.schoolapplication.repositories.ClassroomRepository
import com.example.schoolapplication.utils.AnnouncementReadStore
import com.example.schoolapplication.utils.IntentKeys
import com.example.schoolapplication.utils.buildAnnouncementList
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import kotlinx.coroutines.launch

class ActivitySpecificClass_Announcements : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_announcements)

        val back = findViewById<ImageView>(R.id.iv_back)
        val rv = findViewById<RecyclerView>(R.id.rv_announcements)
        val fab = findViewById<ExtendedFloatingActionButton>(R.id.fab_mark_all_read)

        back.setOnClickListener { finish() }

        val classroomId =
            intent.getStringExtra(IntentKeys.EXTRA_CLASS_ID)
                ?: return finishWithError("Classroom ID is missing")

        lifecycleScope.launch {
            val announcements =
                ClassroomRepository.getClassAnnouncements(classroomId)

            val readIds =
                AnnouncementReadStore.getReadIds(
                    this@ActivitySpecificClass_Announcements
                )



            announcements.forEach {
                it.isRead = readIds.contains(it.id)
            }

            if (announcements.isEmpty()) {
                Toast.makeText(
                    this@ActivitySpecificClass_Announcements,
                    "No announcements available",
                    Toast.LENGTH_SHORT
                ).show()
            }

            fun rebuild() {
                val items = buildAnnouncementList(
                    announcements.sortedByDescending { it.time }
                )
                rv.adapter = AnnouncementAdapter(items)
            }

            rv.layoutManager =
                LinearLayoutManager(this@ActivitySpecificClass_Announcements)

            rebuild()

            // ✅ Show FAB only if needed
            fab.isVisible = announcements.any { !it.isRead }

            // ✅ Mark only THIS CLASS as read
            fab.setOnClickListener {
                val ids = announcements.map { it.id }

                AnnouncementReadStore.markAllAsRead(
                    this@ActivitySpecificClass_Announcements,
                    ids
                )

                announcements.forEach { it.isRead = true }

                rebuild()
                fab.isVisible = false
            }

            // Optional polish
            rv.addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                    if (dy > 0) fab.shrink() else fab.extend()
                }
            })
        }
    }

    private fun finishWithError(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        finish()
    }
}

