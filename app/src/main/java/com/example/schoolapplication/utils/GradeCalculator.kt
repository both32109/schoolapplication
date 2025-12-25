package com.example.schoolapplication.utils

import com.example.schoolapplication.models.*
import com.example.schoolapplication.models.assessments.Assessment
import com.example.schoolapplication.models.assessments.AssessmentType
import com.example.schoolapplication.models.grading.CategoryTotal

fun calculateCategoryTotals(assessments: List<Assessment>): List<CategoryTotal> {

    // 1. Initialize categories
    val categories = linkedMapOf(
        AssessmentType.ASSIGNMENT to CategoryTotal("Assignment", 0, 0),
        AssessmentType.QUIZ to CategoryTotal("Quiz", 0, 0),
        AssessmentType.MIDTERM_EXAM to CategoryTotal("Midterm Exam", 0, 0),
        AssessmentType.FINAL_EXAM to CategoryTotal("Final Exam", 0, 0)
    )

    // 2. Aggregate scores
    assessments.forEach { assessment ->
        val category = categories[assessment.type] ?: return@forEach

        // Always count max score
        category.total += assessment.maxScore

        // Earned score:
        // - submitted & graded → score
        // - submitted but ungraded → 0
        // - unsubmitted → 0
        category.earned += assessment.studentSubmission?.score ?: 0
    }

    // 3. Compute overall
    val overallTotal = CategoryTotal(
        name = "Overall",
        earned = categories.values.sumOf { it.earned },
        total = categories.values.sumOf { it.total }
    )

    // 4. Return list with Overall at the bottom
    return categories.values.toList() + overallTotal
}



// Formats score for UI display
fun formatScore(earned: Int?, total: Int): String {
    return if (earned == null || total == 0) {
        "— / $total"
    } else {
        "$earned / $total"
    }
}

fun mapAssessmentsForStudent(
    assessments: List<Assessment>,
    studentId: String
): List<Assessment> {
    return assessments.map { assessment ->
        val submission = assessment.submissions
            ?.firstOrNull { it.studentId == studentId }

        assessment.copy(
            studentSubmission = submission
        )
    }
}