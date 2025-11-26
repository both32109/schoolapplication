package com.example.schoolapplication.repositories

import com.example.schoolapplication.model.ClassMaterial
import com.example.schoolapplication.model.Classroom

object ClassroomRepository {
    private val classrooms = mutableListOf<Classroom>()

    fun getClassroomById(id: String): Classroom? {
        return classrooms.find { it.id == id }
    }

    fun addClassroom(classroom: Classroom) {
        classrooms.add(classroom)
    }

    fun addMaterial(classroomId: String, material: ClassMaterial) {
        getClassroomById(classroomId)?.addMaterial(material)
    }

    fun deleteMaterial(classroomId: String, materialId: String) {
        getClassroomById(classroomId)?.materials?.removeIf { it.id == materialId }
    }

    // Sample data for testing
    fun populateMockData() {
        val teacher = com.example.schoolapplication.model.Teacher("t1", "Mr. Smith", "smith@school.com")
        val classroom = Classroom("c1", "Math 101", teacher, false, 0xFFBB86FC.toInt())
        val material = ClassMaterial("m1", "Algebra Notes", "url_to_file", com.example.schoolapplication.model.FileType.PDF, teacher.name, java.time.LocalDateTime.now())
        classroom.addMaterial(material)
        addClassroom(classroom)
    }
}
