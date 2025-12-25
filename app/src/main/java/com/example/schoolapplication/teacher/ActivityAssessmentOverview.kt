    package com.example.schoolapplication.teacher


    import android.os.Bundle
    import android.view.View
    import android.widget.Button
    import android.widget.EditText
    import android.widget.ImageView
    import android.widget.PopupMenu
    import android.widget.TextView
    import androidx.appcompat.app.AlertDialog
    import androidx.appcompat.app.AppCompatActivity
    import androidx.lifecycle.lifecycleScope
    import com.example.schoolapplication.R
    import com.example.schoolapplication.models.assessments.submissions.UpdateAssessmentRequest
    import com.example.schoolapplication.repositories.ClassroomRepository
    import com.example.schoolapplication.utils.IntentKeys
    import kotlinx.coroutines.launch
    import java.time.LocalDateTime
    import java.time.format.DateTimeFormatter
    import java.util.Calendar
    import android.app.DatePickerDialog
    import android.app.TimePickerDialog
    import android.content.Intent
    import android.widget.Toast
    import androidx.activity.result.contract.ActivityResultContracts
    import androidx.cardview.widget.CardView
    import androidx.recyclerview.widget.LinearLayoutManager
    import androidx.recyclerview.widget.RecyclerView
    import com.example.schoolapplication.adapter.TeacherSubmissionAdapter
    import com.example.schoolapplication.universal.assessments.ActivitySpecificAssessment
    import com.example.schoolapplication.utils.IntentKeys.EXTRA_ASSESSMENT_ID
    import com.example.schoolapplication.utils.IntentKeys.EXTRA_CLASS_ID
    import com.example.schoolapplication.utils.IntentKeys.EXTRA_READ_ONLY
    import com.example.schoolapplication.utils.IntentKeys.EXTRA_STUDENT_ID
    import com.example.schoolapplication.utils.IntentKeys.EXTRA_SUBMISSION_ID


    class ActivityAssessmentOverview : AppCompatActivity() {

        private var editMode = false
        private lateinit var assessmentId: String
        private lateinit var classroomId: String
        private var dueDate: LocalDateTime? = null
        private lateinit var rvSubmissions: RecyclerView
        private lateinit var submissionAdapter: TeacherSubmissionAdapter

        private val gradeLauncher =
            registerForActivityResult(
                ActivityResultContracts.StartActivityForResult()
            ) { result ->
                if (result.resultCode == RESULT_OK) {
                    reloadAssessment()
                }
            }

        private fun reloadAssessment() {
            lifecycleScope.launch {
                val classroom =
                    ClassroomRepository.getClassroomById(classroomId)
                        ?: return@launch

                val assessment = classroom.assessments
                    .firstOrNull { it.id == assessmentId }
                    ?: return@launch

                submissionAdapter.update(assessment.submissions.orEmpty())
            }
        }



        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            setContentView(R.layout.activity_teacher_assessment_detail)

            classroomId = intent.getStringExtra(IntentKeys.EXTRA_CLASS_ID) ?: return finish()
            assessmentId = intent.getStringExtra(IntentKeys.EXTRA_ASSESSMENT_ID) ?: return finish()


            val btnBack = findViewById<ImageView>(R.id.btn_back)
            val btnMore = findViewById<ImageView>(R.id.btn_more)
            val btnSave = findViewById<Button>(R.id.btn_save)

            val etTitle = findViewById<EditText>(R.id.et_title)
            val etInstructions = findViewById<EditText>(R.id.et_instructions)
            val etMaxScore = findViewById<EditText>(R.id.et_max_score)
            val tvDueDate = findViewById<TextView>(R.id.tv_due_date)
            val tvUploadedDate = findViewById<TextView>(R.id.tv_uploaded_date)
            val btnAiSummary = findViewById<CardView>(R.id.btn_ai_summary)


            rvSubmissions = findViewById(R.id.rv_submissions)

            submissionAdapter = TeacherSubmissionAdapter(mutableListOf()) { submission ->
                val intent = Intent(this, ActivitySpecificAssessment::class.java).apply {
                    putExtra(EXTRA_CLASS_ID, classroomId)
                    putExtra(EXTRA_ASSESSMENT_ID, assessmentId)
                    putExtra(EXTRA_SUBMISSION_ID, submission.id)
                    putExtra(EXTRA_STUDENT_ID, submission.studentId)
                    putExtra(EXTRA_READ_ONLY, true)
                }

                gradeLauncher.launch(intent)

            }


            rvSubmissions.layoutManager = LinearLayoutManager(this)
            rvSubmissions.adapter = submissionAdapter


            lifecycleScope.launch {
                val classroom =
                    ClassroomRepository.getClassroomById(classroomId) ?: return@launch

                val assessment = classroom.assessments
                    .firstOrNull { it.id == assessmentId } ?: return@launch

                tvUploadedDate.text = assessment.createdAt?.let {
                    val parsed = LocalDateTime.parse(it.replace("Z", ""))
                    "Uploaded: " + parsed.format(
                        DateTimeFormatter.ofPattern("MMM dd yyyy, HH:mm")
                    )
                } ?: "Uploaded: —"


                etTitle.setText(assessment.title)
                etInstructions.setText(assessment.instructions)
                etMaxScore.setText(assessment.maxScore.toString())

                dueDate = assessment.dueDate
                tvDueDate.text =
                    assessment.dueDate.format(DateTimeFormatter.ofPattern("d/M/yyyy HH:mm"))

                val submissions = assessment.submissions.orEmpty()

                if (submissions.isEmpty()) {
                    findViewById<TextView>(R.id.tv_submissions_header).visibility = View.GONE
                    rvSubmissions.visibility = View.GONE
                    btnAiSummary.visibility = View.GONE
                } else {
                    findViewById<TextView>(R.id.tv_submissions_header).visibility = View.VISIBLE
                    rvSubmissions.visibility = View.VISIBLE
                    btnAiSummary.visibility = View.VISIBLE

                    submissionAdapter.update(submissions)
                }
            }


            tvDueDate.setOnClickListener {
                if (!editMode) return@setOnClickListener

                pickDateTime { selected ->
                    dueDate = selected
                    tvDueDate.text =
                        selected.format(DateTimeFormatter.ofPattern("d/M/yyyy HH:mm"))
                }
            }

            btnBack.setOnClickListener { finish() }

            btnMore.setOnClickListener {
                PopupMenu(this, it, 0, 0, R.style.App_PopupMenu).apply {
                    inflate(R.menu.menu_assessment_teacher)
                    setOnMenuItemClickListener { item ->
                        when (item.itemId) {
                            R.id.action_edit -> {
                                enableEditMode(
                                    etTitle,
                                    etInstructions,
                                    etMaxScore,
                                    tvDueDate,
                                    btnSave
                                )
                                true
                            }
                            R.id.action_delete -> {
                                confirmDelete()
                                true
                            }
                            else -> false
                        }
                    }
                }.show()
            }

            btnAiSummary.setOnClickListener {
                lifecycleScope.launch {
                    Toast.makeText(this@ActivityAssessmentOverview, "Generating summary...", Toast.LENGTH_SHORT).show()

                    val classroom =
                        ClassroomRepository.getClassroomById(classroomId) ?: return@launch

                    val assessment = classroom.assessments
                        .firstOrNull { it.id == assessmentId }
                        ?: return@launch

                    val submissions = assessment.submissions.orEmpty()

                    val totalStudents = classroom.students.size
                    val submittedCount = submissions.size
                    val gradedCount = submissions.count { it.score != null }

                    if (gradedCount == 0) {
                        AlertDialog.Builder(this@ActivityAssessmentOverview)
                            .setTitle("There are No Graded Submissions")
                            .setMessage("Please grade at least one submission before generating an AI summary.")
                            .setPositiveButton("OK", null)
                            .show()
                        return@launch
                    }

                    val aiResult = ClassroomRepository.getAssessmentAiSummary(
                        submissions,
                        assessment.maxScore
                    )

                    if (aiResult == null) {
                        Toast.makeText(this@ActivityAssessmentOverview, "AI unavailable. Waking up AI.", Toast.LENGTH_SHORT).show()
                        return@launch
                    }

                    val message = buildString {
                        append("Submissions: $submittedCount / $totalStudents (Students)\n")
                        append("Graded: $gradedCount / $submittedCount (Submissions)\n\n")
                        append("Average score: ${aiResult.average}\n\n")
                        append(aiResult.summary)
                    }

                    AlertDialog.Builder(this@ActivityAssessmentOverview)
                        .setTitle("AI Performance Summary")
                        .setMessage(message)
                        .setPositiveButton("OK", null)
                        .show()
                }
            }


            btnSave.setOnClickListener {
                if (dueDate == null) {
                    tvDueDate.error = "Select due date"
                    return@setOnClickListener
                }

                lifecycleScope.launch {
                    val request = UpdateAssessmentRequest(
                        title = etTitle.text.toString(),
                        instructions = etInstructions.text.toString(),
                        dueDate = dueDate!!,
                        maxScore = etMaxScore.text.toString().toInt()
                    )

                    // 🔥 optimistic UI
                    Toast.makeText(
                        this@ActivityAssessmentOverview,
                        "Assessment updated",
                        Toast.LENGTH_SHORT
                    ).show()

                    val updated = ClassroomRepository.updateAssessment(
                        classroomId,
                        assessmentId,
                        request
                    )

                    if (updated != null) {
                        intent.putExtra(
                            IntentKeys.EXTRA_UPDATED_ASSESSMENT,
                            updated
                        )
                        setResult(RESULT_OK, intent)
                    }

                    disableEditMode(etTitle, etInstructions, etMaxScore, tvDueDate, btnSave)
                }
            }



        }

        private fun enableEditMode(
            title: EditText,
            instructions: EditText,
            maxScore: EditText,
            dueDate: TextView,
            save: Button
        ) {
            editMode = true
            title.isEnabled = true
            instructions.isEnabled = true
            maxScore.isEnabled = true
            dueDate.isEnabled = true
            save.visibility = View.VISIBLE
        }

        private fun disableEditMode(
            title: EditText,
            instructions: EditText,
            maxScore: EditText,
            dueDate: TextView,
            save: Button
        ) {
            editMode = false
            title.isEnabled = false
            instructions.isEnabled = false
            maxScore.isEnabled = false
            dueDate.isEnabled = false
            save.visibility = View.GONE
        }

        private fun confirmDelete() {
            AlertDialog.Builder(this)
                .setTitle("Delete Assessment")
                .setMessage("This will permanently delete this assessment and all submissions.")
                .setPositiveButton("Delete") { _, _ ->
                    deleteAssessment()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        private fun deleteAssessment() {
            lifecycleScope.launch {
                val success = ClassroomRepository.deleteAssessment(classroomId, assessmentId)

                if (success) {
                    Toast.makeText(
                        this@ActivityAssessmentOverview,
                        "Assessment deleted",
                        Toast.LENGTH_SHORT
                    ).show()

                    setResult(RESULT_OK) // 🔥 tell previous screen to refresh
                    finish()             // 🔥 leave this screen
                } else {
                    Toast.makeText(
                        this@ActivityAssessmentOverview,
                        "Failed to delete assessment",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }


        private fun pickDateTime(onPicked: (LocalDateTime) -> Unit) {
            val now = Calendar.getInstance()

            DatePickerDialog(
                this,
                { _, year, month, day ->
                    TimePickerDialog(
                        this,
                        { _, hour, minute ->
                            onPicked(LocalDateTime.of(year, month + 1, day, hour, minute))
                        },
                        now.get(Calendar.HOUR_OF_DAY),
                        now.get(Calendar.MINUTE),
                        true
                    ).show()
                },
                now.get(Calendar.YEAR),
                now.get(Calendar.MONTH),
                now.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

    }
