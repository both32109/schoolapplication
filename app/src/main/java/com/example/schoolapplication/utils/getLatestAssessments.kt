package com.example.schoolapplication.utils

import com.example.schoolapplication.models.Assessment
import com.example.schoolapplication.models.Classroom

fun Classroom.getLatestAssessments(limit: Int = 3): List<Assessment> {
    return assessments.sortedByDescending { it.dueDate }.take(limit)
}

