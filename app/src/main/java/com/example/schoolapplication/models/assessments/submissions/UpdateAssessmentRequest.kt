package com.example.schoolapplication.models.assessments.submissions

import java.time.LocalDateTime

data class UpdateAssessmentRequest(
    val title: String,
    val instructions: String,
    val dueDate: LocalDateTime,
    val maxScore: Int
)

