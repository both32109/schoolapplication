package com.example.schoolapplication.models.announcement

import com.example.schoolapplication.models.classroom.Classroom
import com.example.schoolapplication.models.assessments.Assessment
import com.example.schoolapplication.models.assessments.AssessmentType
import com.example.schoolapplication.models.assessments.submissions.Submission
import com.example.schoolapplication.models.classmaterial.ClassMaterial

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
        time = dueDate,

        // ✅ REQUIRED for ActivitySpecificAssessment
        assessmentId = id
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

fun Submission.toTeacherAnnouncement(
    c: Classroom,
    assessmentId: String,
    assessmentTitle: String
): Announcement {

    val name = studentName ?: "A student"

    return Announcement(
        id = "SUB_$id",
        classId = c.id,
        className = c.name,
        colorIdentifier = c.color_identifier,
        title = "$name submitted $assessmentTitle", // ✅ HERE
        category = AnnouncementCategory.SUBMISSION,
        time = submittedAt!!,
        assessmentId = assessmentId,
        submissionId = id,
        studentId = studentId
    )
}


fun Submission.toGradedAnnouncement(
    c: Classroom,
    assessmentId: String,
    assessmentTitle: String
): Announcement {
    return Announcement(
        id = "GRADED_$id",
        classId = c.id,
        className = c.name,
        colorIdentifier = c.color_identifier,
        title = "$assessmentTitle graded",
        category = AnnouncementCategory.GRADED,
        time = gradedAt!!,

        assessmentId = assessmentId,
        submissionId = id,
        studentId = studentId
    )
}







