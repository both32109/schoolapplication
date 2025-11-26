package com.example.schoolapplication.model

class Student(id: String, name: String, email: String) : User(id, name, email) {
    val classesEnrolled = mutableListOf<Classroom>()
}