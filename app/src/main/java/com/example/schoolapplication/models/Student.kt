package com.example.schoolapplication.models

import java.io.Serializable


class Student(id: String, name: String, email: String, var profilePicture: String? = null) : User(id, name, email), Serializable {
    val classesEnrolled = mutableListOf<Classroom>()
}

