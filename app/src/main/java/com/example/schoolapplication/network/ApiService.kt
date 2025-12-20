package com.example.schoolapplication.network

import com.example.schoolapplication.models.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    /* ---------- AUTH ---------- */

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @POST("auth/signup")
    suspend fun signup(@Body body: SignupRequest)

    @PUT("students/{id}")
    suspend fun updateStudent(
        @Path("id") id: String,
        @Body body: Map<String, String>
    ): Student

    @PUT("teachers/{id}")
    suspend fun updateTeacher(
        @Path("id") id: String,
        @Body body: Map<String, String>
    ): Teacher

    @Multipart
    @POST("users/{id}/profile-picture")
    suspend fun uploadProfilePicture(
        @Path("id") id: String,
        @Part file: MultipartBody.Part,
        @Part("role") role: RequestBody
    ): Map<String, String>


    /* ---------- STUDENT ---------- */
    @GET("students/{studentId}")
    suspend fun getStudentById(
        @Path("studentId") studentId: String
    ): Student

    /* ---------- TEACHER ---------- */

    @GET("classrooms/{classroomId}")
    suspend fun getClassroomByIdTeacher(
        @Path("classroomId") classroomId: String
    ): Classroom

    @GET("teachers/{teacherId}/classes")
    suspend fun getTeacherClassrooms(
        @Path("teacherId") teacherId: String
    ): List<Classroom>

    @GET("teachers/{teacherId}")
    suspend fun getTeacherById(
        @Path("teacherId") teacherId: String
    ): Teacher



    /* ---------- CLASSROOM ---------- */
    @GET("classrooms/{classroomId}")
    suspend fun getClassroomById(
        @Path("classroomId") classroomId: String,
        @Query("studentId") studentId: String
    ): Classroom

    @POST("classrooms/{classroomId}/students")
    suspend fun addStudentToClassroom(
        @Path("classroomId") classroomId: String,
        @Body body: Map<String, String>
    )

    @DELETE("classrooms/{classroomId}/students/{studentId}")
    suspend fun removeStudentFromClassroom(
        @Path("classroomId") classroomId: String,
        @Path("studentId") studentId: String
    ): retrofit2.Response<Unit>


    @POST("teachers/{teacherId}/classes")
    suspend fun createClassroom(
        @Path("teacherId") teacherId: String,
        @Body body: CreateClassRequest
    ): Classroom

    @DELETE("classrooms/{classroomId}")
    suspend fun deleteClassroom(
        @Path("classroomId") classroomId: String
    ): retrofit2.Response<Unit>




    /* ---------- MATERIALS ---------- */
    @GET("classrooms/{classroomId}/materials")
    suspend fun getMaterials(
        @Path("classroomId") classroomId: String
    ): List<ClassMaterial>

    @POST("classrooms/{classroomId}/materials")
    suspend fun addMaterial(
        @Path("classroomId") classroomId: String,
        @Body body: AddMaterialRequest
    )

    @Multipart
    @POST("classrooms/{classroomId}/materials/upload")
    suspend fun uploadMaterial(
        @Path("classroomId") classroomId: String,
        @Part file: MultipartBody.Part,
        @Part("title") title: RequestBody,
        @Part("fileType") fileType: RequestBody,
        @Part("uploaderName") uploaderName: RequestBody
    ): ClassMaterial


    @DELETE("classrooms/{classroomId}/materials/{materialId}")
    suspend fun deleteMaterial(
        @Path("classroomId") classroomId: String,
        @Path("materialId") materialId: String
    ): Response<Unit>

    /* ---------- ASSESSMENTS ---------- */
    @GET("classrooms/{classroomId}/assessments")
    suspend fun getAssessments(
        @Path("classroomId") classroomId: String,
        @Query("studentId") studentId: String?,
        @Query("role") role: String
    ): List<Assessment>

    @GET("classrooms/{classroomId}/assessments/{assessmentId}")
    suspend fun getAssessmentById(
        @Path("classroomId") classroomId: String,
        @Path("assessmentId") assessmentId: String
    ): Assessment

    @POST("submissions/{submissionId}/grade")
    suspend fun gradeSubmission(
        @Path("submissionId") submissionId: String,
        @Body body: GradeSubmissionRequest
    )


    @POST("classrooms/{classroomId}/assessments")
    suspend fun createAssessment(
        @Path("classroomId") classroomId: String,
        @Body request: CreateAssessmentRequest
    ): Assessment

    @PUT("classrooms/{classroomId}/assessments/{assessmentId}")
    suspend fun updateAssessment(
        @Path("classroomId") classroomId: String,
        @Path("assessmentId") assessmentId: String,
        @Body request: UpdateAssessmentRequest
    ): Assessment

    @DELETE("classrooms/{classroomId}/assessments/{assessmentId}")
    suspend fun deleteAssessment(
        @Path("classroomId") classroomId: String,
        @Path("assessmentId") assessmentId: String
    ): retrofit2.Response<Unit>


    /* ---------- SUBMISSION ---------- */
    @POST("assessments/{assessmentId}/submit")
    suspend fun submitAssessment(
        @Path("assessmentId") assessmentId: String,
        @Body submission: SubmissionRequest
    )

    @GET("classrooms/{classroomId}/assessments/{assessmentId}/submissions/{submissionId}")
    suspend fun getAssessmentSubmission(
        @Path("classroomId") classroomId: String,
        @Path("assessmentId") assessmentId: String,
        @Path("submissionId") submissionId: String
    ): AssessmentSubmissionResponse

}
