package com.example.schoolapplication.models.ai

data class AiSummaryRequest(
    val scores: List<Int>,
    val maxScore: Int
)
