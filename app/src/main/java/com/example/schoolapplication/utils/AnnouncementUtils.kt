package com.example.schoolapplication.utils

import com.example.schoolapplication.models.announcement.Announcement
import com.example.schoolapplication.models.announcement.AnnouncementListItem

fun buildAnnouncementList(announcements: List<Announcement>): List<AnnouncementListItem> {
    return announcements
        .sortedByDescending { it.time } // Sort announcements by time (descending)
        .groupBy { it.time.toLocalDate() } // Group by date (ignoring the time part)
        .flatMap { (date, list) ->
            listOf(AnnouncementListItem.DateHeader(date)) + // Add DateHeader for each date
                    list.map { AnnouncementListItem.AnnouncementEntry(it) } // Add AnnouncementEntry for each announcement
        }
}
