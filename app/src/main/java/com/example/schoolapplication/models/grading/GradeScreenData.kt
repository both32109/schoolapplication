package com.example.schoolapplication.models.grading

import com.example.schoolapplication.models.grading.CategoryTotal

data class GradeScreenData(
    val className: String,
    val categoryTotals: List<CategoryTotal>
)
