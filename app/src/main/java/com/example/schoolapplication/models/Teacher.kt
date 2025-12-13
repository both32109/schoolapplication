package com.example.schoolapplication.models

import java.io.Serializable

class Teacher(id: String, name: String, email: String, var profilePicture: String? = null) : User(id, name, email), Serializable {
    val classesTaught = mutableListOf<Classroom>()
}

