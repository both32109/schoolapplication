package com.example.schoolapplication.models

import java.time.LocalDateTime

data class Announcement(
    val id: String,
    val classId: String,
    val className: String,
    val colorIdentifier: Int,
    val title: String,
    val category: AnnouncementCategory,
    val time: LocalDateTime
)

