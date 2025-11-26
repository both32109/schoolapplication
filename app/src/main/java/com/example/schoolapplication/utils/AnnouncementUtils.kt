package com.example.schoolapplication.utils

import com.example.schoolapplication.model.Announcement
import com.example.schoolapplication.model.AnnouncementListItem
import java.time.LocalDate

fun buildAnnouncementList(announcements: List<Announcement>): List<AnnouncementListItem> {
    return announcements
        .sortedByDescending { it.time }
        .groupBy { it.time.toLocalDate() }
        .flatMap { (date, list) ->
            listOf(AnnouncementListItem.DateHeader(date)) +
                    list.map { AnnouncementListItem.AnnouncementEntry(it) }
        }
}
