package com.example.schoolapplication.models

fun Assessment.toAnnouncement(c: Classroom): Announcement {
    return Announcement(
        id = id,
        classId = c.id,
        className = c.name,
        colorIdentifier = c.color_identifier,
        title = "$title Uploaded",
        category = when (type) {
            AssessmentType.ASSIGNMENT -> AnnouncementCategory.ASSIGNMENT
            AssessmentType.QUIZ -> AnnouncementCategory.QUIZ
            AssessmentType.MIDTERM_EXAM -> AnnouncementCategory.MIDTERM_EXAM
            AssessmentType.FINAL_EXAM -> AnnouncementCategory.FINAL_EXAM
        },
        time = dueDate
    )
}

fun ClassMaterial.toAnnouncement(c: Classroom): Announcement {
    return Announcement(
        id = id,
        classId = c.id,
        className = c.name,
        colorIdentifier = c.color_identifier,
        title = "$title Uploaded",
        category = AnnouncementCategory.CLASS_MATERIAL,
        time = uploadDate
    )
}
