package com.example.schoolapplication.model

import java.time.LocalDateTime

data class ClassMaterial(
    val id: String,
    val title: String,
    val fileUrl: String,
    val fileType: FileType,
    val uploadedBy: String,            // Teacher ID or name
    val uploadDate: LocalDateTime
)
