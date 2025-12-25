package com.example.schoolapplication.universal.assessments

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.adapter.AttachmentAdapter
import com.example.schoolapplication.models.assessments.Assessment
import com.example.schoolapplication.models.assessments.submissions.SubmissionRequest
import com.example.schoolapplication.models.user.UserSession
import com.example.schoolapplication.models.blockchain.BlockchainHashRequest
import com.example.schoolapplication.network.RetrofitClient
import com.example.schoolapplication.repositories.ClassroomRepository
import com.example.schoolapplication.utils.IntentKeys
import com.facebook.shimmer.ShimmerFrameLayout
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class ActivitySpecificAssessment : AppCompatActivity() {

    // Layout containers
    private lateinit var shimmer: ShimmerFrameLayout
    private lateinit var content: View

    // Header
    private lateinit var backButton: ImageView
    private lateinit var titleText: TextView

    // Body
    private lateinit var uploadedDateText: TextView
    private lateinit var scoreText: TextView
    private lateinit var dueDateText: TextView
    private lateinit var instructionsText: TextView
    private lateinit var unsubmittedCheckbox: CheckBox

    // Submission
    private lateinit var addAttachmentText: TextView
    private lateinit var submitButton: Button
    private lateinit var answerEditText: EditText
    private lateinit var commentEditText: EditText
    private lateinit var attachmentsRecycler: RecyclerView

    private val selectedFiles = mutableListOf<Uri>()
    private lateinit var attachmentAdapter: AttachmentAdapter

    private lateinit var classroomId: String
    private lateinit var assessmentId: String
    private lateinit var currentAssessment: Assessment
    private lateinit var pastDeadlineCheckbox: CheckBox
    private var submissionId: String? = null
    private var readOnly = false
    private var overrideStudentId: String? = null
    private lateinit var scoreInput: EditText
    private lateinit var saveGradeButton: Button
    private lateinit var blockchainHashLabel: TextView
    private lateinit var blockchainHashText: TextView


    private var isSubmitting = false

    private val filePickerLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let {
                if (selectedFiles.size < 5) {
                    selectedFiles.add(it)
                    attachmentAdapter.notifyItemInserted(selectedFiles.lastIndex)
                } else {
                    Toast.makeText(this, "Max 5 attachments", Toast.LENGTH_SHORT).show()
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_specific_assessment)

        classroomId = intent.getStringExtra(IntentKeys.EXTRA_CLASS_ID) ?: return finish()
        assessmentId = intent.getStringExtra(IntentKeys.EXTRA_ASSESSMENT_ID) ?: return finish()
        submissionId = intent.getStringExtra(IntentKeys.EXTRA_SUBMISSION_ID)

        readOnly = intent.getBooleanExtra(
            IntentKeys.EXTRA_READ_ONLY,
            false
        )

        overrideStudentId =
            intent.getStringExtra(IntentKeys.EXTRA_STUDENT_ID)


        bindViews()
        setupRecycler()
        setupListeners()
        loadAssessment()
    }

    private fun bindViews() {
        shimmer = findViewById(R.id.shimmer)
        content = findViewById(R.id.content)

        backButton = findViewById(R.id.backButton)
        titleText = findViewById(R.id.specificAssessmentTitle)

        uploadedDateText = findViewById(R.id.uploadedDateText)
        scoreText = findViewById(R.id.scoreText)
        dueDateText = findViewById(R.id.dueDateText)
        instructionsText = findViewById(R.id.instructionsText)
        unsubmittedCheckbox = findViewById(R.id.unsubmittedCheckbox)
        pastDeadlineCheckbox = findViewById(R.id.pastdeadlineCheckBox)

        addAttachmentText = findViewById(R.id.addAttachmentText)
        submitButton = findViewById(R.id.submitButton)
        answerEditText = findViewById(R.id.answerEditText)
        commentEditText = findViewById(R.id.commentEditText)
        attachmentsRecycler = findViewById(R.id.attachmentsRecycler)

        scoreInput = findViewById(R.id.scoreInput)
        saveGradeButton = findViewById(R.id.saveGradeButton)

        blockchainHashLabel = findViewById(R.id.blockchainHashLabel)
        blockchainHashText = findViewById(R.id.blockchainHashText)

        content.visibility = View.GONE
        shimmer.startShimmer()
    }

    private fun setupRecycler() {
        attachmentAdapter = AttachmentAdapter(
            selectedFiles,
            onRemoveClick = { uri ->
                val index = selectedFiles.indexOf(uri)
                if (index >= 0) {
                    selectedFiles.removeAt(index)
                    attachmentAdapter.notifyItemRemoved(index)
                }
            },
            onOpenClick = { uri ->
                openAttachment(uri)
            }
        )

        attachmentsRecycler.layoutManager = LinearLayoutManager(this)
        attachmentsRecycler.adapter = attachmentAdapter
    }

    private fun openAttachment(uri: Uri) {
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = uri
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            startActivity(
                Intent.createChooser(intent, "Open attachment")
            )

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "No app found to open this file",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private val isTeacherGrading: Boolean
        get() = UserSession.role == "TEACHER"
                && readOnly
                && overrideStudentId != null

    private fun setupListeners() {
        backButton.setOnClickListener { finish() }
        addAttachmentText.setOnClickListener { filePickerLauncher.launch("*/*") }
        submitButton.setOnClickListener { handleSubmit() }
        saveGradeButton.setOnClickListener {
            handleSaveGrade()
        }

    }
    private fun handleSaveGrade() {
        val submission = currentAssessment.studentSubmission
            ?: return finishWithError("No submission")

        val score = scoreInput.text.toString().toIntOrNull()
            ?: return Toast.makeText(this, "Invalid score", Toast.LENGTH_SHORT).show()

        if (score < 0 || score > currentAssessment.maxScore) {
            Toast.makeText(
                this,
                "Score must be between 0 and ${currentAssessment.maxScore}",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        lifecycleScope.launch {
            try {
                val gradedAt = LocalDateTime.now().toString()

                ClassroomRepository.gradeSubmission(
                    submissionId = submission.id,
                    score = score,
                    comment = commentEditText.text.toString()
                )

                // ✅ SUCCESS
                Toast.makeText(
                    this@ActivitySpecificAssessment,
                    "Grade saved",
                    Toast.LENGTH_SHORT
                ).show()

                // 🔗 Blockchain hash (AFTER grading)
                val hashResponse = RetrofitClient.blockchainApi.getBlockchainHash(
                    BlockchainHashRequest(
                        submissionId = submission.id,
                        score = score,
                        gradedAt = gradedAt
                    )
                )

                // Show hash in UI
                blockchainHashLabel.visibility = View.VISIBLE
                blockchainHashText.visibility = View.VISIBLE
                blockchainHashText.text = hashResponse.hash


                setResult(RESULT_OK)

            } catch (e: HttpException) {
                // ❌ REAL backend failure
                Toast.makeText(
                    this@ActivitySpecificAssessment,
                    "Failed to save grade (${e.code()})",
                    Toast.LENGTH_SHORT
                ).show()
            }
            // 🚫 DO NOT catch generic Exception
        }
    }



    private fun loadAssessment() {
        lifecycleScope.launch {

            when {
                readOnly && overrideStudentId != null -> {
                    loadStudentAssessmentReadOnly()
                }

                UserSession.role == "STUDENT" -> {
                    loadStudentAssessment()
                }

                UserSession.role == "TEACHER" -> {
                    loadTeacherSubmission()
                }

                else -> finish()
            }

        }
    }

    private suspend fun loadStudentAssessmentReadOnly() {
        val classroom = ClassroomRepository.getClassroomById(classroomId)
            ?: return finishWithError("Classroom not found")

        val assessment = classroom.assessments
            .find { it.id == assessmentId }
            ?: return finishWithError("Assessment not found")

        // Find this student's submission
        val submission = assessment.submissions
            ?.find { it.studentId == overrideStudentId }

        currentAssessment = assessment.copy(
            studentSubmission = submission
        )

        populateData()
        lockStudentInputs()

        if (isTeacherGrading) {
            showTeacherGradingUI()
        }

        showContent()
    }

    private fun showTeacherGradingUI() {
        scoreInput.visibility = View.VISIBLE
        saveGradeButton.visibility = View.VISIBLE
        commentEditText.isEnabled = true

        val submission = currentAssessment.studentSubmission ?: return

        scoreInput.setText(submission.score?.toString() ?: "")

        if (submission.score != null && submission.gradedAt != null) {
            lifecycleScope.launch {
                try {
                    val hashResponse =
                        RetrofitClient.blockchainApi.getBlockchainHash(
                            BlockchainHashRequest(
                                submissionId = submission.id,
                                score = submission.score,
                                gradedAt = submission.gradedAt.toString()
                            )
                        )

                    blockchainHashLabel.visibility = View.VISIBLE
                    blockchainHashText.visibility = View.VISIBLE
                    blockchainHashText.text = hashResponse.hash

                } catch (e: HttpException) {
                    // Blockchain unavailable → DO NOT crash
                    blockchainHashLabel.visibility = View.VISIBLE
                    blockchainHashText.visibility = View.VISIBLE
                    blockchainHashText.text = "Hash unavailable"
                }
            }
        }
    }

    private fun lockStudentInputs() {
        addAttachmentText.visibility = View.GONE
        submitButton.visibility = View.GONE
        unsubmittedCheckbox.visibility = View.GONE
        pastDeadlineCheckbox.visibility = View.GONE
        answerEditText.isEnabled = false
    }

    private fun hideStudentSubmissionControls() {
        addAttachmentText.visibility = View.GONE
        submitButton.visibility = View.GONE
        unsubmittedCheckbox.visibility = View.GONE
        pastDeadlineCheckbox.visibility = View.GONE
    }

    private suspend fun loadStudentAssessment() {
        val classroom = ClassroomRepository.getClassroomById(classroomId)
        val assessment = classroom?.assessments?.find { it.id == assessmentId }

        if (assessment == null) {
            Toast.makeText(this, "Assessment not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        currentAssessment = assessment
        populateData()
        updateUIBasedOnStatus()
        showContent()
    }

    private suspend fun loadTeacherSubmission() {
        try {
            readOnly = true

            val submissionId = submissionId
                ?: return finishWithError("Submission ID missing")

            val result = ClassroomRepository.getAssessmentWithSubmission(
                classroomId,
                assessmentId,
                submissionId
            ) ?: return finishWithError("Submission not found")

            val (assessment, submission) = result

            currentAssessment = assessment.copy(
                studentSubmission = submission
            )

            populateData()
            showTeacherUI()
            showContent()

        } catch (e: Exception) {
            finishWithError("Failed to load submission")
        }
    }



    private fun showTeacherUI() {
        addAttachmentText.visibility = View.GONE
        submitButton.visibility = View.GONE
        answerEditText.isEnabled = false
        commentEditText.isEnabled = false
    }


    private fun populateData() {
        titleText.text = currentAssessment.title
        instructionsText.text = currentAssessment.instructions

        // ✅ SCORE TEXT (THIS WAS MISSING)
        val earned = currentAssessment.studentSubmission?.score
        val max = currentAssessment.maxScore
        scoreText.text = if (earned == null) {
            "Score: — / $max"
        } else {
            "Score: $earned / $max"
        }

        val dueFormatted =
            currentAssessment.dueDate.format(DateTimeFormatter.ofPattern("MMM dd yyyy, HH:mm"))
        dueDateText.text = "(Due: $dueFormatted)"

        uploadedDateText.text = currentAssessment.createdAt?.let {
            val parsed = LocalDateTime.parse(
                it.replace("Z", "")
            )
            "Uploaded: " + parsed.format(
                DateTimeFormatter.ofPattern("MMM dd yyyy")
            )
        } ?: "Uploaded: —"


        currentAssessment.studentSubmission?.let { submission ->
            answerEditText.setText(submission.writtenAnswer ?: "")
            commentEditText.setText(submission.comment ?: "")
            submission.fileAttachments.forEach { selectedFiles.add(Uri.parse(it)) }
            attachmentAdapter.notifyDataSetChanged()
        }
    }

    private fun showContent() {
        shimmer.stopShimmer()
        shimmer.visibility = View.GONE
        content.visibility = View.VISIBLE
        content.startAnimation(
            AnimationUtils.loadAnimation(this, android.R.anim.fade_in)
        )
    }

    private fun finishWithError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun updateUIBasedOnStatus() {
        val now = LocalDateTime.now()
        val submitted = currentAssessment.studentSubmission != null
        val late = now.isAfter(currentAssessment.dueDate)

        when {
            submitted -> {
                unsubmittedCheckbox.text = "Submitted"
                unsubmittedCheckbox.isChecked = true
                submitButton.text = "Submitted"
                lockInputs()
            }
            late -> {
                unsubmittedCheckbox.visibility = View.GONE
                pastDeadlineCheckbox.visibility = View.VISIBLE
                pastDeadlineCheckbox.setTextColor(Color.RED)
                submitButton.text = "Deadline Reached"
                submitButton.setBackgroundColor(Color.RED)
                lockInputs()
            }
            else -> {
                unsubmittedCheckbox.text = "Unsubmitted"
                unsubmittedCheckbox.isChecked = false
                unlockInputs()
            }
        }
    }

    private fun lockInputs() {
        addAttachmentText.isEnabled = false
        submitButton.isEnabled = false
        answerEditText.isEnabled = false
        commentEditText.isEnabled = false
    }

    private fun unlockInputs() {
        addAttachmentText.isEnabled = true
        submitButton.isEnabled = true
        answerEditText.isEnabled = true
        commentEditText.isEnabled = true
    }

    private fun handleSubmit() {
        if (readOnly) {
            Toast.makeText(this, "Read-only view", Toast.LENGTH_SHORT).show()
            return
        }

        if (isSubmitting) return

        val answer = answerEditText.text.toString().trim()
        if (answer.isEmpty() && selectedFiles.isEmpty()) {
            Toast.makeText(this, "Provide an answer or attachment", Toast.LENGTH_SHORT).show()
            return
        }

        val studentId = ClassroomRepository.getCurrentStudent()?.id
        if (studentId == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        isSubmitting = true
        submitButton.isEnabled = false
        submitButton.text = "Submitting..."

        val submissionRequest = SubmissionRequest(
            studentId = studentId,
            submittedAt = LocalDateTime.now(),
            fileAttachments = selectedFiles.map { it.toString() },
            writtenAnswer = answer.ifEmpty { null },
            comment = commentEditText.text.toString().ifEmpty { null }
        )

        lifecycleScope.launch {
            try {
                ClassroomRepository.submitAssessment(assessmentId, submissionRequest)
                setResult(RESULT_OK)
                Toast.makeText(this@ActivitySpecificAssessment, "Submitted!", Toast.LENGTH_SHORT).show()
                finish()
            } catch (e: HttpException) {
                if (e.code() == 409) {
                    Toast.makeText(
                        this@ActivitySpecificAssessment,
                        "You have already submitted this assessment",
                        Toast.LENGTH_LONG
                    ).show()
                    finish()
                } else {
                    Toast.makeText(
                        this@ActivitySpecificAssessment,
                        "Submission failed",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

        }

    }

}
