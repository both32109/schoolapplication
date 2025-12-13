package com.example.schoolapplication.models

import java.time.LocalDateTime
import java.io.Serializable

data class Submission(
    val submittedAt: LocalDateTime? = null,
    val fileAttachments: List<String> = emptyList(), // URLs after upload (multiple 5 max)
    val writtenAnswer: String? = null,
    val comment: String? = null,
    val score: Int? = null
) : Serializable


