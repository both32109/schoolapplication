package com.example.schoolapplication.models

data class AttendanceSummary(
    val attended: Int,
    val total: Int
) {
    override fun toString(): String = "$attended/$total"
}