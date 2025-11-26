package com.example.schoolapplication.model


import java.time.LocalDateTime

data class Assessment(
    val id: String = "",
    val title: String = "",
    val type: AssessmentType,
    val instructions: String = "",
    val dueDate: LocalDateTime = LocalDateTime.now(),
    val attachmentUrl: String? = null, // e.g. PDF, Google Form link, etc.
    val maxScore: Int = 0,

    // Student-specific fields
    val studentSubmission: Submission? = null
)