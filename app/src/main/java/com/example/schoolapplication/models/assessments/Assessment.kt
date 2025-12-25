package com.example.schoolapplication.models.assessments

import com.example.schoolapplication.models.assessments.submissions.Submission
import com.google.gson.annotations.SerializedName
import java.io.Serializable
import java.time.LocalDateTime

data class Assessment(
    @SerializedName("_id")
    val id: String,
    val title: String,
    val type: AssessmentType,
    val instructions: String,

    @SerializedName("createdAt")
    val createdAt: String?,
    val dueDate: LocalDateTime,
    val attachmentUrl: String?,
    val maxScore: Int,

    // 👨‍🎓 student-only
    var studentSubmission: Submission?,

    // 👨‍🏫 teacher-only
    var submissions: List<Submission>? = emptyList(),

    val submissionCount: Int? = null,
    val totalStudents: Int? = null
) : Serializable

