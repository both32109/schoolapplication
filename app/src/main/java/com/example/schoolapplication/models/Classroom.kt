package com.example.schoolapplication.models

import java.io.Serializable

class Classroom(
    val id: String,
    val name: String,
    val teacher: Teacher,
    val color_identifier: Int, // store as an Android color int
    var isExpanded: Boolean = false
) : Serializable {
    val students = mutableListOf<Student>()
    val materials = mutableListOf<ClassMaterial>()
    val assessments = mutableListOf<Assessment>()

    fun addMaterial(material: ClassMaterial) {
        materials.add(material)
    }

    fun addAssessment(assessment: Assessment) {
        assessments.add(assessment)
    }

    fun enrollStudent(student: Student) {
        students.add(student)
    }
}
