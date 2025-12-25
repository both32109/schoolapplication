package com.example.schoolapplication.models.assessments

import com.example.schoolapplication.models.assessments.submissions.Submission

data class AssessmentSubmissionResponse(
    val assessment: Assessment,
    val submission: Submission
)

