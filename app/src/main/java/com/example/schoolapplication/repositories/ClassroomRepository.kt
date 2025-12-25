package com.example.schoolapplication.repositories

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.schoolapplication.models.ai.AiSummaryRequest
import com.example.schoolapplication.models.ai.AiSummaryResponse
import com.example.schoolapplication.models.announcement.Announcement
import com.example.schoolapplication.models.announcement.toAnnouncement
import com.example.schoolapplication.models.announcement.toGradedAnnouncement
import com.example.schoolapplication.models.announcement.toTeacherAnnouncement
import com.example.schoolapplication.models.assessments.Assessment
import com.example.schoolapplication.models.assessments.CreateAssessmentRequest
import com.example.schoolapplication.models.assessments.FileType
import com.example.schoolapplication.models.assessments.submissions.Submission
import com.example.schoolapplication.models.assessments.submissions.SubmissionRequest
import com.example.schoolapplication.models.assessments.submissions.UpdateAssessmentRequest
import com.example.schoolapplication.models.classmaterial.ClassMaterial
import com.example.schoolapplication.models.classroom.Classroom
import com.example.schoolapplication.models.classroom.CreateClassRequest
import com.example.schoolapplication.models.grading.GradeSubmissionRequest
import com.example.schoolapplication.models.user.Student
import com.example.schoolapplication.models.user.UserSession
import com.example.schoolapplication.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.time.LocalDateTime

object ClassroomRepository {

    private val api = RetrofitClient.api
    private var currentStudent: Student? = null


    /* ---------- USER ---------- */

    suspend fun updateProfile(
        name: String,
        email: String,
        password: String?
    ) {
        val id = UserSession.userId ?: return

        val body = mutableMapOf(
            "name" to name,
            "email" to email
        )

        if (!password.isNullOrBlank()) {
            body["password"] = password
        }

        if (UserSession.role == "STUDENT") {
            api.updateStudent(id, body)
        } else {
            api.updateTeacher(id, body)
        }

        UserSession.userName = name
    }

    suspend fun fetchAndSetCurrentUser(studentId: String): Student? =
        withContext(Dispatchers.IO) {
            try {
                val student = api.getStudentById(studentId)
                currentStudent = student
                student
            } catch (e: retrofit2.HttpException) {
                null
            } catch (e: Exception) {
                null
            }
        }

    fun getCurrentStudent(): Student? = currentStudent


    /* ---------- CLASSROOMS ---------- */

    suspend fun getAllClassrooms(): List<Classroom> {
        return currentStudent?.classesEnrolled ?: emptyList()
    }

    // TEACHER
    suspend fun getTeacherClasses(): List<Classroom> {
        val teacherId = UserSession.userId ?: return emptyList()

        return withContext(Dispatchers.IO) {
            try {
                api.getTeacherClassrooms(teacherId)
            } catch (e: Exception) {
                Log.e("TEACHER_CLASSES", "Failed to load classes", e)
                emptyList()
            }
        }
    }

    suspend fun addStudentToClassroom(
        classroomId: String,
        studentEmail: String
    ) {
        withContext(Dispatchers.IO) {
            api.addStudentToClassroom(
                classroomId,
                mapOf("email" to studentEmail)
            )
        }
    }

    fun updateCurrentStudentProfilePicture(url: String) {
        currentStudent = currentStudent?.copy(profilePicture = url)
    }

    suspend fun removeStudentFromClassroom(
        classroomId: String,
        studentId: String
    ): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val response = api.removeStudentFromClassroom(classroomId, studentId)
                response.isSuccessful
            } catch (e: Exception) {
                false
            }
        }
    }


    suspend fun getClassroomById(classroomId: String): Classroom? {
        return withContext(Dispatchers.IO) {
            try {
                if (UserSession.role == "STUDENT") {
                    val studentId = currentStudent?.id ?: return@withContext null
                    api.getClassroomById(classroomId, studentId)
                } else {
                    // ✅ TEACHER PATH
                    api.getClassroomByIdTeacher(classroomId)
                }
            } catch (e: Exception) {
                null
            }
        }
    }


    suspend fun getAllClassroomsWithDetails(): List<Classroom> {
        return when (UserSession.role) {

            "STUDENT" -> {
                val student = currentStudent ?: return emptyList()
                student.classesEnrolled.mapNotNull { getClassroomById(it.id) }
            }

            "TEACHER" -> {
                getTeacherClasses().mapNotNull { getClassroomById(it.id) }
            }

            else -> emptyList()
        }
    }

    suspend fun deleteClassroom(classroomId: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val response = api.deleteClassroom(classroomId)
                response.isSuccessful
            } catch (e: Exception) {
                Log.e("DELETE_CLASS", "Failed", e)
                false
            }
        }
    }


    suspend fun createClass(
        name: String,
        colorIdentifier: Int
    ): Classroom? {
        val teacherId = UserSession.userId ?: return null

        return withContext(Dispatchers.IO) {
            try {
                api.createClassroom(
                    teacherId,
                    CreateClassRequest(name, colorIdentifier)
                )
            } catch (e: Exception) {
                Log.e("CREATE_CLASS", "Failed", e)
                null
            }
        }
    }


    /* ---------- ASSESSMENTS ---------- */

    suspend fun getAssessments(classroomId: String): List<Assessment> {
        return withContext(Dispatchers.IO) {
            try {
                when (UserSession.role) {
                    "STUDENT" -> {
                        val studentId = currentStudent?.id ?: return@withContext emptyList()
                        api.getAssessments(
                            classroomId = classroomId,
                            studentId = studentId,
                            role = "STUDENT"
                        )
                    }

                    "TEACHER" -> {
                        api.getAssessments(
                            classroomId = classroomId,
                            studentId = null,
                            role = "TEACHER"
                        )
                    }

                    else -> emptyList()
                }
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    suspend fun createAssessment(
        classroomId: String,
        request: CreateAssessmentRequest
    ): Assessment? {
        return withContext(Dispatchers.IO) {
            try {
                api.createAssessment(classroomId, request)
            } catch (e: Exception) {
                Log.e("CREATE_ASSESSMENT", "Failed to create assessment", e)
                null
            }
        }
    }

    suspend fun updateAssessment(
        classroomId: String,
        assessmentId: String,
        request: UpdateAssessmentRequest
    ): Assessment? {
        return withContext(Dispatchers.IO) {
            try {
                api.updateAssessment(classroomId, assessmentId, request)
            } catch (e: Exception) {
                null
            }
        }
    }

    suspend fun getAssessmentById(
        classroomId: String,
        assessmentId: String
    ): Assessment? {
        return withContext(Dispatchers.IO) {
            try {
                api.getAssessmentById(classroomId, assessmentId)
            } catch (e: Exception) {
                null
            }
        }
    }

    suspend fun gradeSubmission(
        submissionId: String,
        score: Int,
        comment: String
    ) {
        withContext(Dispatchers.IO) {
            api.gradeSubmission(
                submissionId,
                GradeSubmissionRequest(score, comment)
            )
        }
    }



    suspend fun deleteAssessment(
        classroomId: String,
        assessmentId: String
    ): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val response = api.deleteAssessment(classroomId, assessmentId)
                response.isSuccessful
            } catch (e: Exception) {
                Log.e("DELETE_ASSESSMENT", "Failed", e)
                false
            }
        }
    }



    // TEACHER: Home page assessment preview (all classes, max 5)
    suspend fun getAllAssessmentsForTeacher(): List<Pair<Assessment, Classroom>> {

        val classrooms = getAllClassroomsWithDetails()

        return classrooms
            .flatMap { classroom ->
                classroom.assessments.map { assessment ->
                    assessment to classroom
                }
            }
            .sortedByDescending { it.first.dueDate }
            .take(5)
    }

    suspend fun getUnsubmittedAssessments(classroomId: String): List<Assessment> {
        val now = LocalDateTime.now()
        return getAssessments(classroomId).filter {
            it.studentSubmission == null && it.dueDate.isAfter(now)
        }
    }


    suspend fun getAllUnsubmittedAssessments(): List<Pair<Assessment, Classroom>> {
        return getAllClassroomsWithDetails().flatMap { classroom ->
            classroom.assessments
                .filter { it.studentSubmission == null }
                .map { it to classroom }
        }
    }

    suspend fun getAllAnnouncements(): List<Announcement> {
        return when (UserSession.role) {
            "TEACHER" -> getTeacherAnnouncements()
            else -> getStudentAnnouncements()
        }
    }

    suspend fun getClassAnnouncements(classroomId: String): List<Announcement> {
        return when (UserSession.role) {
            "TEACHER" -> getTeacherAnnouncements(classroomId)
            else -> {
                val classroom = getClassroomById(classroomId) ?: return emptyList()
                getStudentAnnouncements(classroom)
            }
        }
    }



    private suspend fun getStudentAnnouncements(
        classroom: Classroom? = null
    ): List<Announcement> {

        val classrooms =
            if (classroom != null) listOf(classroom)
            else getAllClassroomsWithDetails()

        return classrooms.flatMap { c ->

            val materials = c.materials.map { it.toAnnouncement(c) }

            val assessments = c.assessments.map { it.toAnnouncement(c) }

            val graded = c.assessments
                .mapNotNull { assessment ->
                    assessment.studentSubmission
                        ?.takeIf { it.score != null && it.gradedAt != null }
                        ?.toGradedAnnouncement(
                            c = c,
                            assessmentId = assessment.id,     // ✅ KEY FIX
                            assessmentTitle = assessment.title
                        )

                }

            materials + assessments + graded
        }
    }

    suspend fun getAssessmentWithSubmission(
        classroomId: String,
        assessmentId: String,
        submissionId: String
    ): Pair<Assessment, Submission>? {

        return withContext(Dispatchers.IO) {
            try {
                val res = api.getAssessmentSubmission(
                    classroomId,
                    assessmentId,
                    submissionId
                )
                res.assessment to res.submission
            } catch (e: Exception) {
                null
            }
        }
    }


    //Single classroom
    private suspend fun getTeacherAnnouncements(
        classroomId: String
    ): List<Announcement> {

        val classroom = api.getClassroomByIdTeacher(classroomId)

        return classroom.assessments.flatMap { assessment ->
            assessment.submissions.orEmpty().map { submission ->
                submission.toTeacherAnnouncement(
                    c = classroom,
                    assessmentId = assessment.id,
                    assessmentTitle = assessment.title
                )
            }
        }
    }



    //All classes
    private suspend fun getTeacherAnnouncements(): List<Announcement> {
        val classrooms = getAllClassroomsWithDetails()

        return classrooms.flatMap { classroom ->
            getTeacherAnnouncements(classroom.id)
        }
    }

    /* ---------- MATERIALS ---------- */

    suspend fun getMaterials(classroomId: String): List<ClassMaterial> {
        return api.getMaterials(classroomId)
    }

    suspend fun deleteMaterial(classroomId: String, materialId: String) {
        val res = api.deleteMaterial(classroomId, materialId)
        if (!res.isSuccessful) {
            throw Exception("Delete failed")
        }
    }

    suspend fun uploadMaterial(
        classroomId: String,
        uri: Uri,
        title: String,
        fileType: FileType,
        context: Context
    ) {
        val inputStream = context.contentResolver.openInputStream(uri)!!
        val bytes = inputStream.readBytes()

        val requestFile =
            bytes.toRequestBody("application/octet-stream".toMediaType())

        val fileName = uri.lastPathSegment ?: "material"

        val body = MultipartBody.Part.createFormData(
            "file",
            fileName,
            requestFile
        )

        api.uploadMaterial(
            classroomId,
            body,
            title.toRequestBody("text/plain".toMediaType()),
            fileType.name.toRequestBody("text/plain".toMediaType()),
            "Teacher".toRequestBody("text/plain".toMediaType())
        )
    }

    // STUDENT home preview (max 5)
    suspend fun getStudentAssessmentPreview(classroomId: String): List<Assessment> {
        val now = LocalDateTime.now()

        return getAssessments(classroomId)
            .filter {
                it.studentSubmission == null && it.dueDate.isAfter(now)
            }
            .sortedBy { it.dueDate }
            .take(5)
    }

    // TEACHER home preview (max 5)
    suspend fun getTeacherAssessmentPreview(classroomId: String): List<Assessment> {
        return getAssessments(classroomId)
            .sortedByDescending { it.dueDate }
            .take(5)
    }



    /* ---------- SUBMISSION ---------- */

    suspend fun submitAssessment(
        assessmentId: String,
        submission: SubmissionRequest
    ) {
        api.submitAssessment(assessmentId, submission)
    }









    suspend fun getAssessmentAiSummary(
        submissions: List<Submission>,
        maxScore: Int
    ): AiSummaryResponse? {
        return try {
            val scores = submissions
                .mapNotNull { it.score }

            if (scores.isEmpty()) return null

            RetrofitClient.aiApi.getAiSummary(
                AiSummaryRequest(
                    scores = scores,
                    maxScore = maxScore
                )
            )
        } catch (e: Exception) {
            null
        }
    }

}
