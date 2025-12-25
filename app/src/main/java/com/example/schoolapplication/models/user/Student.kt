package com.example.schoolapplication.models.user

import com.example.schoolapplication.models.classroom.Classroom
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class Student(
    @SerializedName("_id")
    val id: String,
    val name: String,
    val email: String,
    val profilePicture: String?,
    val classesEnrolled: List<Classroom> = emptyList()
) : Serializable
