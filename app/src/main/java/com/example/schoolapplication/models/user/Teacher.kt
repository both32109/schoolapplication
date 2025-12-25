package com.example.schoolapplication.models.user

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class Teacher(
    @SerializedName("_id")
    val id: String,
    val name: String,
    val email: String,
    val profilePicture: String?
) : Serializable
