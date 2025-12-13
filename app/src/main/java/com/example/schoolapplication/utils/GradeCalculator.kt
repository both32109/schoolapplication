package com.example.schoolapplication.utils

import com.example.schoolapplication.models.*

fun calculateCategoryTotals(assessments: List<Assessment>): List<CategoryTotal> {
    // Initialize all categories with zero scores
    val categories = mutableMapOf(
        AssessmentType.ASSIGNMENT to CategoryTotal("Assignment", 0, 0),
        AssessmentType.QUIZ to CategoryTotal("Quiz", 0, 0),
        AssessmentType.MIDTERM_EXAM to CategoryTotal("Midterm Exam", 0, 0),
        AssessmentType.FINAL_EXAM to CategoryTotal("Final Exam", 0, 0)
    )

    // Sum scores for each category
    assessments.forEach { assessment ->
        val categoryTotal = categories[assessment.type] ?: return@forEach
        categoryTotal.total += assessment.maxScore
        categoryTotal.earned += assessment.studentSubmission?.score ?: 0
    }

    return categories.values.toList()
}



// Formats score for UI display
fun formatScore(earned: Int?, total: Int): String {
    return if (earned == null || total == 0) {
        "— / $total"
    } else {
        "$earned / $total"
    }
}
