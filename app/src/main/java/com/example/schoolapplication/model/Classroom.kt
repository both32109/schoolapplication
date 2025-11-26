package com.example.schoolapplication.model

class Classroom(
    val id: String,
    val name: String,
    val teacher: Teacher,
    val isExpanded: Boolean = false,
    val color_identifier: Int // store as an Android color int
) {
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
