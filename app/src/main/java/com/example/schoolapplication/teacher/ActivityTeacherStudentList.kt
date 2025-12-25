package com.example.schoolapplication.teacher

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.adapter.TeacherStudentAdapter
import com.example.schoolapplication.models.user.Student
import com.example.schoolapplication.repositories.ClassroomRepository
import com.example.schoolapplication.utils.IntentKeys
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import kotlinx.coroutines.launch

class ActivityTeacherStudentList : AppCompatActivity() {

    private lateinit var classroomId: String
    private lateinit var adapter: TeacherStudentAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_teacher_student_list)

        classroomId =
            intent.getStringExtra(IntentKeys.EXTRA_CLASS_ID)
                ?: return finish()

        findViewById<ImageView>(R.id.iv_back).setOnClickListener {
            finish()
        }

        val rv = findViewById<RecyclerView>(R.id.rv_students)
        rv.layoutManager = LinearLayoutManager(this)

        adapter = TeacherStudentAdapter(
            onClick = { student ->
                startActivity(
                    Intent(this, ActivityTeacherStudentProfile::class.java).apply {
                        putExtra(IntentKeys.EXTRA_CLASS_ID, classroomId)
                        putExtra(IntentKeys.EXTRA_STUDENT_ID, student.id)
                        putExtra(IntentKeys.EXTRA_READ_ONLY, true)
                    }
                )
            },
            onLongClick = { student ->
                confirmRemoveStudent(student)
            }
        )


        rv.adapter = adapter

        findViewById<ExtendedFloatingActionButton>(R.id.fab_add_student)
            .setOnClickListener {
                showAddStudentDialog()
            }

        loadStudents()
    }

    private fun confirmRemoveStudent(student: Student) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Remove Student")
            .setMessage("Remove ${student.name} from this class?")
            .setPositiveButton("Remove") { _, _ ->
                lifecycleScope.launch {
                    val success = ClassroomRepository.removeStudentFromClassroom(
                        classroomId,
                        student.id
                    )

                    if (success) {
                        loadStudents()
                    } else {
                        Toast.makeText(
                            this@ActivityTeacherStudentList,
                            "Failed to remove student",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showAddStudentDialog() {
        val input = android.widget.EditText(this).apply {
            hint = "Student email"
        }

        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Add Student")
            .setMessage("Enter student email")
            .setView(input)
            .setPositiveButton("Add") { _, _ ->
                val email = input.text.toString().trim()
                if (email.isNotEmpty()) {
                    addStudentByEmail(email)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun addStudentByEmail(email: String) {
        lifecycleScope.launch {
            try {
                ClassroomRepository.addStudentToClassroom(
                    classroomId = classroomId,
                    studentEmail = email
                )

                loadStudents() // 🔥 refresh list immediately
            } catch (e: Exception) {
                android.widget.Toast.makeText(
                    this@ActivityTeacherStudentList,
                    "Failed to add student",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            }
        }
    }



    private fun loadStudents() {
        lifecycleScope.launch {
            val classroom =
                ClassroomRepository.getClassroomById(classroomId)
                    ?: return@launch

            adapter.submitList(classroom.students)
        }
    }
}
