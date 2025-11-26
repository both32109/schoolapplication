package com.example.schoolapplication.model

class Teacher(id: String, name: String, email: String) : User(id, name, email) {
    val classesTaught = mutableListOf<Classroom>()
}