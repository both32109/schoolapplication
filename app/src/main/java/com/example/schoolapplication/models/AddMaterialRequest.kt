package com.example.schoolapplication.models

data class AddMaterialRequest(
    val title: String,
    val fileUrl: String,
    val fileType: String,
    val uploaderName: String
)
