package com.example.schoolapplication.models.assessments

import java.time.LocalDateTime

data class CreateAssessmentRequest(
    val title: String,
    val type: AssessmentType,
    val instructions: String,
    val dueDate: LocalDateTime,
    val maxScore: Int
)
