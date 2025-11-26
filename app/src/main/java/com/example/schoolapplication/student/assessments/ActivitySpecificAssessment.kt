package com.example.schoolapplication.student.assessments

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.schoolapplication.R
import com.example.schoolapplication.model.Assessment
import com.example.schoolapplication.model.AssessmentType
import com.example.schoolapplication.model.Submission
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class ActivitySpecificAssessment : AppCompatActivity() {

    private lateinit var backButton: ImageView
    private lateinit var addAttachmentText: TextView
    private lateinit var submitButton: Button
    private lateinit var attachmentsContainer: LinearLayout
    private lateinit var answerEditText: EditText
    private lateinit var commentEditText: EditText
    private lateinit var unsubmittedCheckbox: CheckBox
    private lateinit var dueDateText: TextView

    private val selectedFiles = mutableListOf<Uri>()

    private lateinit var currentAssessment: Assessment

    private val filePickerLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                result.data?.data?.let { uri ->
                    if (selectedFiles.size < 5) {
                        selectedFiles.add(uri)
                        addAttachmentView(uri)
                    } else {
                        Toast.makeText(this, "You can only attach up to 5 files", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_specific_assessment)

        bindViews()
        setupAssessmentData()
        setupListeners()
        updateUIBasedOnStatus()
    }

    private fun bindViews() {
        backButton = findViewById(R.id.backButton)
        addAttachmentText = findViewById(R.id.addAttachmentText)
        submitButton = findViewById(R.id.submitButton)
        attachmentsContainer = findViewById(R.id.attachmentsContainer)
        answerEditText = findViewById(R.id.answerEditText)
        commentEditText = findViewById(R.id.commentEditText)
        unsubmittedCheckbox = findViewById(R.id.unsubmittedCheckbox)
        dueDateText = findViewById(R.id.dueDateText)
    }

    private fun setupListeners() {
        backButton.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        addAttachmentText.setOnClickListener { openFilePicker() }
        submitButton.setOnClickListener { handleSubmit() }
    }

    private fun setupAssessmentData() {
        // Example — normally you’d receive this from Intent or ViewModel
        currentAssessment = Assessment(
            id = "A1",
            title = "Windows Application #3",
            type = AssessmentType.ASSIGNMENT,
            instructions = "Make a simple student grade project using OOP concepts.",
            dueDate = LocalDateTime.of(2025, 11, 13, 9, 15),
            maxScore = 20,
            studentSubmission = null // or an existing one if already submitted
        )

        val dueFormatted = currentAssessment.dueDate.format(DateTimeFormatter.ofPattern("MMM dd yyyy, HH:mm"))
        dueDateText.text = "(Due: $dueFormatted)"
    }

    private fun openFilePicker() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "*/*"
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        filePickerLauncher.launch(Intent.createChooser(intent, "Select File"))
    }

    private fun addAttachmentView(uri: Uri) {
        val fileName = uri.lastPathSegment ?: "Attachment"
        val textView = TextView(this).apply {
            text = "📎 $fileName"
            textSize = 14f
            setPadding(8, 4, 8, 4)
        }
        attachmentsContainer.addView(textView)
    }

    private fun handleSubmit() {
        val writtenAnswer = answerEditText.text.toString().trim()
        val comment = commentEditText.text.toString().trim()

        if (writtenAnswer.isEmpty() && selectedFiles.isEmpty()) {
            Toast.makeText(this, "Please provide an answer or upload a file", Toast.LENGTH_SHORT).show()
            return
        }

        val submission = Submission(
            submittedAt = LocalDateTime.now(),
            fileAttachments = selectedFiles.map { it.toString() },
            writtenAnswer = writtenAnswer.ifEmpty { null },
            comment = comment.ifEmpty { null },
            score = null
        )

        // Update assessment
        currentAssessment = currentAssessment.copy(studentSubmission = submission)

        Toast.makeText(this, "Assignment submitted successfully!", Toast.LENGTH_SHORT).show()

        updateUIBasedOnStatus()
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    private fun updateUIBasedOnStatus() {
        val now = LocalDateTime.now()
        val isPastDeadline = now.isAfter(currentAssessment.dueDate)
        val isSubmitted = currentAssessment.studentSubmission != null

        when {
            isSubmitted -> {
                // ✅ Submitted (green check)
                unsubmittedCheckbox.isChecked = true
                unsubmittedCheckbox.text = "Submitted"
                unsubmittedCheckbox.setTextColor(Color.BLACK)
                unsubmittedCheckbox.buttonDrawable = getDrawable(R.drawable.custom_checkbox_selector)
                disableEditingUI(true)
            }

            isPastDeadline -> {
                // ❌ Missed deadline (red X)
                unsubmittedCheckbox.isChecked = true
                unsubmittedCheckbox.text = "Unsubmitted"
                unsubmittedCheckbox.setTextColor(Color.RED)
                unsubmittedCheckbox.buttonDrawable = getDrawable(R.drawable.ic_red_x)
                disableEditingUI(true)
            }

            else -> {
                // 🟡 Before deadline (unchecked)
                unsubmittedCheckbox.isChecked = false
                unsubmittedCheckbox.text = "Unsubmitted"
                unsubmittedCheckbox.setTextColor(Color.BLACK)
                unsubmittedCheckbox.buttonDrawable = getDrawable(R.drawable.custom_checkbox_selector)
                disableEditingUI(false)
            }
        }
    }


    private fun disableEditingUI(disable: Boolean) {
        addAttachmentText.isEnabled = !disable
        answerEditText.isEnabled = !disable
        commentEditText.isEnabled = !disable
        submitButton.isEnabled = !disable

        if (disable) {
            submitButton.alpha = 0.5f // greyed out
            addAttachmentText.alpha = 0.5f
            answerEditText.setBackgroundColor(Color.parseColor("#E0E0E0")) // grey box
        } else {
            submitButton.alpha = 1f
            addAttachmentText.alpha = 1f
        }
    }
}