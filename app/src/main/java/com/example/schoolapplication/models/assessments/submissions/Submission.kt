package com.example.schoolapplication.models.assessments.submissions

import com.google.gson.annotations.SerializedName
import java.io.Serializable
import java.time.LocalDateTime

data class Submission(
    @SerializedName("_id")
    val id: String,
    val studentId: String,
    val studentName: String?,
    val assessmentId: String, // ✅ STRING, not Assessment
    val submittedAt: LocalDateTime?,
    val gradedAt: LocalDateTime?,
    val fileAttachments: List<String> = emptyList(),
    val writtenAnswer: String?,
    val comment: String?,
    val score: Int?
) : Serializable


