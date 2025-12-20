package com.example.schoolapplication.models

import java.time.LocalDateTime

data class CreateAssessmentRequest(
    val title: String,
    val type: AssessmentType,
    val instructions: String,
    val dueDate: LocalDateTime,
    val maxScore: Int
)
