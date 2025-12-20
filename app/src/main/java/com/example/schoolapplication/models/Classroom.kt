package com.example.schoolapplication.models

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class Classroom(
    @SerializedName("_id")
    val id: String,
    val name: String,

    val teacher: Teacher? = null,

    @SerializedName("colorIdentifier")
    val color_identifier: Int,
    val materials: List<ClassMaterial> = emptyList(),
    val assessments: List<Assessment> = emptyList(),

    val students: List<Student> = emptyList(),
    // ✅ UI STATE (NOT sent to server)
    @Transient
    var isExpanded: Boolean = false
) : Serializable
