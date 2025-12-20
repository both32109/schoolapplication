package com.example.schoolapplication.models

import java.time.LocalDateTime

data class SubmissionRequest(
    val studentId: String,
    val submittedAt: LocalDateTime,
    val fileAttachments: List<String>,
    val writtenAnswer: String?,
    val comment: String?
)
