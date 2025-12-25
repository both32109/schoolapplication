package com.example.schoolapplication.models.classmaterial

import com.example.schoolapplication.models.assessments.FileType
import com.google.gson.annotations.SerializedName
import java.io.Serializable
import java.time.LocalDateTime

data class ClassMaterial(
    @SerializedName("_id")
    val id: String,
    val title: String,
    val fileUrl: String,
    val fileType: FileType,
    val uploaderName: String,
    val uploadDate: LocalDateTime
) : Serializable
