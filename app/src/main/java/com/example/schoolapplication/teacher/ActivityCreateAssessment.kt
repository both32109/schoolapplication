package com.example.schoolapplication.teacher

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.schoolapplication.R
import com.example.schoolapplication.models.assessments.AssessmentType
import com.example.schoolapplication.models.assessments.CreateAssessmentRequest
import com.example.schoolapplication.repositories.ClassroomRepository
import com.example.schoolapplication.utils.IntentKeys
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.util.*

class ActivityCreateAssessment : AppCompatActivity() {

    private lateinit var classroomId: String
    private var dueDate: LocalDateTime? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_assessment)

        classroomId = intent.getStringExtra(IntentKeys.EXTRA_CLASS_ID) ?: run {
            finish(); return
        }

        val etTitle = findViewById<EditText>(R.id.et_title)
        val etInstructions = findViewById<EditText>(R.id.et_instructions)
        val etMaxScore = findViewById<EditText>(R.id.et_max_score)
        val tvDueDate = findViewById<TextView>(R.id.tv_due_date)
        val spinner = findViewById<Spinner>(R.id.sp_type)
        val btnCreate = findViewById<Button>(R.id.btn_create)

        spinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            AssessmentType.values()
        )

        tvDueDate.setOnClickListener {
            pickDateTime { selected ->
                dueDate = selected
                tvDueDate.text = selected.toString()
            }
        }

        findViewById<ImageView>(R.id.btn_back).setOnClickListener {
            finish()
        }

        btnCreate.setOnClickListener {
            val title = etTitle.text.toString()
            val instructions = etInstructions.text.toString()
            val maxScore = etMaxScore.text.toString().toIntOrNull()
            val type = spinner.selectedItem as AssessmentType

            if (title.isBlank() || instructions.isBlank() || maxScore == null || dueDate == null) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val request = CreateAssessmentRequest(
                    title = title,
                    type = type,
                    instructions = instructions,
                    dueDate = dueDate!!,
                    maxScore = maxScore
                )

                val result = ClassroomRepository.createAssessment(classroomId, request)
                if (result != null) finish()
                else Toast.makeText(this@ActivityCreateAssessment, "Failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun pickDateTime(onPicked: (LocalDateTime) -> Unit) {
        val now = Calendar.getInstance()
        DatePickerDialog(this, { _, y, m, d ->
            TimePickerDialog(this, { _, h, min ->
                onPicked(LocalDateTime.of(y, m + 1, d, h, min))
            }, now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), true).show()
        }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH)).show()
    }
}
