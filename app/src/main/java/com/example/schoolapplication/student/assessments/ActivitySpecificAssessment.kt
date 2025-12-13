package com.example.schoolapplication.student.assessments

import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.adapter.AttachmentAdapter
import com.example.schoolapplication.models.Assessment
import com.example.schoolapplication.models.Submission
import com.example.schoolapplication.repositories.ClassroomRepository
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class ActivitySpecificAssessment : AppCompatActivity() {

    private lateinit var backButton: ImageView
    private lateinit var addAttachmentText: TextView
    private lateinit var submitButton: Button
    private lateinit var attachmentsRecycler: RecyclerView
    private lateinit var answerEditText: EditText
    private lateinit var commentEditText: EditText
    private lateinit var unsubmittedCheckbox: CheckBox
    private lateinit var dueDateText: TextView

    private val selectedFiles = mutableListOf<Uri>()
    private lateinit var attachmentAdapter: AttachmentAdapter

    private lateinit var currentAssessment: Assessment

    private val filePickerLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let {
                if (selectedFiles.size < 5) {
                    selectedFiles.add(uri)
                    attachmentAdapter.notifyItemInserted(selectedFiles.size - 1)
                } else {
                    Toast.makeText(this, "Max 5 attachments", Toast.LENGTH_SHORT).show()
                }
            }
        }

    private lateinit var classroomId: String
    private lateinit var assessmentId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_specific_assessment)

        bindViews()
        setupRecycler()
        getAssessmentFromIntent()
        populateData()
        setupListeners()
        updateUIBasedOnStatus()
    }

    private fun bindViews() {
        backButton = findViewById(R.id.backButton)
        addAttachmentText = findViewById(R.id.addAttachmentText)
        submitButton = findViewById(R.id.submitButton)
        attachmentsRecycler = findViewById(R.id.attachmentsRecycler)
        answerEditText = findViewById(R.id.answerEditText)
        commentEditText = findViewById(R.id.commentEditText)
        unsubmittedCheckbox = findViewById(R.id.unsubmittedCheckbox)
        dueDateText = findViewById(R.id.dueDateText)
    }

    private fun setupRecycler() {
        attachmentAdapter = AttachmentAdapter(selectedFiles) { uri ->
            val index = selectedFiles.indexOf(uri)
            selectedFiles.remove(uri)
            attachmentAdapter.notifyItemRemoved(index)
        }

        attachmentsRecycler.layoutManager = LinearLayoutManager(this)
        attachmentsRecycler.adapter = attachmentAdapter
    }

    private fun getAssessmentFromIntent() {
        classroomId = intent.getStringExtra("classId") ?: return finish()
        assessmentId = intent.getStringExtra("assessmentId") ?: return finish()

        val classroom = ClassroomRepository.getClassroomById(classroomId)
        currentAssessment = classroom?.assessments?.find { it.id == assessmentId }
            ?: return finish()
    }

    private fun populateData() {
        findViewById<TextView>(R.id.specificAssessmentTitle).text = currentAssessment.title
        findViewById<TextView>(R.id.instructionsText).text = currentAssessment.instructions

        val scoreText = findViewById<TextView>(R.id.scoreText)
        currentAssessment.studentSubmission?.score?.let { earned ->
            scoreText.text = "Score: $earned/${currentAssessment.maxScore}"
        } ?: run {
            scoreText.text = "Score: -/${currentAssessment.maxScore}"
        }


        val dueFormatted =
            currentAssessment.dueDate.format(DateTimeFormatter.ofPattern("MMM dd yyyy, HH:mm"))
        dueDateText.text = "(Due: $dueFormatted)"

        // Load existing submission if any
        currentAssessment.studentSubmission?.let { submission ->
            answerEditText.setText(submission.writtenAnswer ?: "")
            commentEditText.setText(submission.comment ?: "")

            submission.fileAttachments.forEach { path ->
                selectedFiles.add(Uri.parse(path))
            }
            attachmentAdapter.notifyDataSetChanged()
        }
    }

    private fun setupListeners() {
        backButton.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        addAttachmentText.setOnClickListener { filePickerLauncher.launch("*/*") }
        submitButton.setOnClickListener { handleSubmit() }
    }

    private fun handleSubmit() {
        val answer = answerEditText.text.toString().trim()
        val comment = commentEditText.text.toString().trim()

        if (answer.isEmpty() && selectedFiles.isEmpty()) {
            Toast.makeText(this, "Provide an answer or attachment", Toast.LENGTH_SHORT).show()
            return
        }

        val submission = Submission(
            submittedAt = LocalDateTime.now(),
            fileAttachments = selectedFiles.map { it.toString() },
            writtenAnswer = answer.ifEmpty { null },
            comment = comment.ifEmpty { null }
        )

        // Update the real assessment in the repository
        ClassroomRepository.getClassroomById(classroomId)
            ?.assessments
            ?.find { it.id == assessmentId }
            ?.studentSubmission = submission

        updateUIBasedOnStatus()

        Toast.makeText(this, "Submitted!", Toast.LENGTH_SHORT).show()

        setResult(RESULT_OK)
    }

    private fun updateUIBasedOnStatus() {
        val now = LocalDateTime.now()
        val passedDeadline = now.isAfter(currentAssessment.dueDate)
        val submitted = currentAssessment.studentSubmission != null

        when {
            submitted -> {
                unsubmittedCheckbox.text = "Submitted"
                unsubmittedCheckbox.isChecked = true
                lockInputs()
            }
            passedDeadline -> {
                unsubmittedCheckbox.text = "Unsubmitted (Late)"
                unsubmittedCheckbox.isChecked = true
                unsubmittedCheckbox.setTextColor(Color.RED)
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
        attachmentAdapter.notifyDataSetChanged()
    }

    private fun unlockInputs() {
        addAttachmentText.isEnabled = true
        submitButton.isEnabled = true
        answerEditText.isEnabled = true
        commentEditText.isEnabled = true
    }
}
