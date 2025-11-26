package com.example.schoolapplication.model

import java.time.LocalDate

sealed class AnnouncementListItem {
    data class DateHeader(val date: LocalDate) : AnnouncementListItem()
    data class AnnouncementEntry(val announcement: Announcement) : AnnouncementListItem()
}