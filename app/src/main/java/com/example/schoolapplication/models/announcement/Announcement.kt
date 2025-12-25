package com.example.schoolapplication.models.announcement

import java.time.LocalDateTime

data class Announcement(
    val id: String,
    val classId: String,
    val className: String,
    val colorIdentifier: Int,
    val title: String,
    val category: AnnouncementCategory,
    val time: LocalDateTime,

    // 🔽 OPTIONAL EXTRAS
    val assessmentId: String? = null,
    val submissionId: String? = null,
    val studentId: String? = null,

    var isRead: Boolean = false
)




