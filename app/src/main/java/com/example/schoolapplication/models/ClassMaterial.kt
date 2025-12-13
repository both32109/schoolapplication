package com.example.schoolapplication.models

import java.time.LocalDateTime

data class ClassMaterial(
    val id: String,
    val title: String,
    val fileUrl: String,
    val fileType: FileType,
    val uploadedBy: String,  // Teacher ID or name
    val uploadDate: LocalDateTime = LocalDateTime.now()  // Default value is the current time
)
