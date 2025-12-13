package com.example.schoolapplication.repositories

import com.example.schoolapplication.R
import com.example.schoolapplication.models.*
import com.example.schoolapplication.utils.calculateCategoryTotals
import java.time.LocalDateTime

object ClassroomRepository {

    private val classrooms = mutableListOf<Classroom>()
    private var currentStudent: Student? = null

    // -----------------------------
    // Student helpers
    // -----------------------------
    fun setCurrentStudent(student: Student) {
        currentStudent = student
    }

    fun getCurrentStudent(): Student? = currentStudent

    // -----------------------------
    // Classroom helpers
    // -----------------------------
    fun getClassroomById(id: String): Classroom? {
        return classrooms.find { it.id == id }
    }

    fun addClassroom(classroom: Classroom) {
        classrooms.add(classroom)
    }

    fun getAllClassrooms(): List<Classroom> = classrooms

    // -----------------------------
    // Materials
    // -----------------------------
    fun addMaterial(classroomId: String, material: ClassMaterial) {
        getClassroomById(classroomId)?.addMaterial(material)
    }

    fun deleteMaterial(classroomId: String, materialId: String) {
        getClassroomById(classroomId)
            ?.materials
            ?.removeIf { it.id == materialId }
    }

    // -----------------------------
    // Assessments
    // -----------------------------
    fun getUnsubmittedAssessments(classroomId: String): List<Assessment> {
        return getClassroomById(classroomId)
            ?.assessments
            ?.filter { it.studentSubmission == null }
            ?: emptyList()
    }

    fun getAllUnsubmittedAssessments(): List<Pair<Assessment, Classroom?>> {
        return classrooms.flatMap { classroom ->
            classroom.assessments
                .filter { it.studentSubmission == null }
                .map { it to classroom }
        }
    }

    // -----------------------------
    // Grades screen
    // -----------------------------
    fun getGradeScreenData(classroomId: String): GradeScreenData? {
        val classroom = getClassroomById(classroomId) ?: return null
        return GradeScreenData(
            className = classroom.name,
            categoryTotals = calculateCategoryTotals(classroom.assessments)
        )
    }

    // -----------------------------
    // Mock data population
    // -----------------------------
    fun populateMockData() {

        // Teachers
        // Mock teachers
        val teacher1 = Teacher("T1", "Mr. Lim", "lim@school.com")
        val teacher2 = Teacher("T2", "Ms. Tan", "tan@school.com", "drawable://${R.drawable.ic_custom_pfp}")
        val teacher3 = Teacher("T3", "Mr. Cruz", "cruz@school.com","drawable://${R.drawable.ic_custom_pfp_2}")
        val teacher4 = Teacher("T4", "Mrs. Reyes", "reyes@school.com", "drawable://${R.drawable.ic_custom_pfp_2}")
        val teacher5 = Teacher("T5", "Ms. Ortega", "ortega@school.com")


        // Students
        val student1 = Student("S1", "John Doe", "john.doe@example.com")
        val student2 = Student("S2", "Jane Smith", "jane.smith@example.com", "https://example.com/student2.jpg")

        setCurrentStudent(student1)

        // Classrooms
        val class1 = Classroom("C1", "Mathematics", teacher1, 0xFFEF5350.toInt())
        val class2 = Classroom("C2", "Science", teacher2, 0xFF42A5F5.toInt())
        val class3 = Classroom("C3", "English", teacher3, 0xFFFFCA28.toInt())
        val class4 = Classroom("C4", "History", teacher4, 0xFFAB47BC.toInt())
        val class5 = Classroom("C5", "Computer Studies", teacher5, 0xFF26A69A.toInt())

        // Enroll students
        student1.classesEnrolled.addAll(listOf(class1, class2, class3, class4, class5))
        student2.classesEnrolled.addAll(listOf(class4, class5))

        // -----------------------------
        // Helper: Add 4 assessments per class with partial submissions
        // -----------------------------
        fun addAssessments(classroom: Classroom, prefix: String) {
            val assessments = listOf(
                Assessment(
                    id = "${classroom.id}_${prefix}1",
                    title = "$prefix Assignment",
                    type = AssessmentType.ASSIGNMENT,
                    instructions = "Complete the assignment",
                    dueDate = LocalDateTime.now().plusDays(2),
                    maxScore = 20
                ),
                Assessment(
                    id = "${classroom.id}_${prefix}2",
                    title = "$prefix Quiz",
                    type = AssessmentType.QUIZ,
                    instructions = "Multiple-choice quiz",
                    dueDate = LocalDateTime.now().plusDays(4),
                    maxScore = 15
                ),
                Assessment(
                    id = "${classroom.id}_${prefix}3",
                    title = "$prefix Midterm Exam",
                    type = AssessmentType.MIDTERM_EXAM,
                    instructions = "Covers chapters 1-3",
                    dueDate = LocalDateTime.now().plusDays(7),
                    maxScore = 40
                ),
                Assessment(
                    id = "${classroom.id}_${prefix}4",
                    title = "$prefix Final Exam",
                    type = AssessmentType.FINAL_EXAM,
                    instructions = "Comprehensive exam",
                    dueDate = LocalDateTime.now().plusDays(10),
                    maxScore = 60
                )
            )

            // Submit only Assignment & Quiz for mock data
            assessments.forEach { assessment ->
                if (assessment.type == AssessmentType.ASSIGNMENT) {
                    assessment.studentSubmission = Submission(
                        score = 16,
                        submittedAt = LocalDateTime.now(),
                        writtenAnswer = "Sample answer",
                        comment = "Good work"
                    )
                } else if (assessment.type == AssessmentType.QUIZ) {
                    assessment.studentSubmission = Submission(
                        score = 10,
                        submittedAt = LocalDateTime.now(),
                        writtenAnswer = "Sample answer",
                        comment = "Well done"
                    )
                }
                // Midterm & Final remain unsubmitted (studentSubmission = null)
                classroom.addAssessment(assessment)
            }
        }

        // Add assessments for all classes
        addAssessments(class1, "Math")
        addAssessments(class2, "Science")
        addAssessments(class3, "English")
        addAssessments(class4, "History")
        addAssessments(class5, "Computer")

        // -----------------------------
        // Class materials
        // -----------------------------
        class1.addMaterial(ClassMaterial("M1", "Math Tutorial Video", "Math Video Link", FileType.VIDEO, "Mr. Lim", LocalDateTime.now()))
        class1.addMaterial(ClassMaterial("M2", "Math Assignment Sheet", "Math Sheet Link", FileType.PDF, "Mr. Lim", LocalDateTime.now()))
        class2.addMaterial(ClassMaterial("M3", "Science Lab Manual", "Science Manual Link", FileType.PDF, "Ms. Tan", LocalDateTime.now()))
        class3.addMaterial(ClassMaterial("M4", "English Reading List", "Reading List Link", FileType.PDF, "Mr. Cruz", LocalDateTime.now()))
        class4.addMaterial(ClassMaterial("M5", "History Documentary", "Documentary Link", FileType.VIDEO, "Mrs. Reyes", LocalDateTime.now()))
        class5.addMaterial(ClassMaterial("M6", "Computer Studies Guide", "Guide Link", FileType.PDF, "Ms. Ortega", LocalDateTime.now()))

        classrooms.addAll(listOf(class1, class2, class3, class4, class5))
    }
}
