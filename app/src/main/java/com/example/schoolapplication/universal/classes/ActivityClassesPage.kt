package com.example.schoolapplication.universal.classes

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.adapter.ClassesAdapter
import com.example.schoolapplication.models.user.UserSession
import com.example.schoolapplication.repositories.ClassroomRepository
import com.example.schoolapplication.student.specific_class.ActivitySpecificClassStudent
import com.example.schoolapplication.utils.IntentKeys
import android.view.View
import android.widget.EditText
import android.widget.Toast
import com.example.schoolapplication.models.classroom.Classroom
import com.example.schoolapplication.teacher.ActivityCreateClass
import com.example.schoolapplication.teacher.ActivitySpecificClassTeacher
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import kotlinx.coroutines.launch

class ActivityClassesPage : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_classes)

        findViewById<ImageView>(R.id.iv_back).setOnClickListener { finish() }

        val rvClasses = findViewById<RecyclerView>(R.id.rv_classes)
        rvClasses.layoutManager = LinearLayoutManager(this)

        val fabCreateClass =
            findViewById<ExtendedFloatingActionButton>(R.id.fab_create_class)

        // ✅ ROLE-BASED UI CONTROL
        if (UserSession.role == "TEACHER") {
            fabCreateClass.visibility = View.VISIBLE
            fabCreateClass.setOnClickListener {
                startActivityForResult(
                    Intent(this, ActivityCreateClass::class.java),
                    1001
                )
            }

        } else {
            fabCreateClass.visibility = View.GONE
        }

        lifecycleScope.launch {
            val classesList = when (UserSession.role) {
                "STUDENT" -> ClassroomRepository.getAllClassrooms()
                "TEACHER" -> ClassroomRepository.getTeacherClasses()
                else -> emptyList()
            }

            Log.d("CLASSES_UI", "role=${UserSession.role}, size=${classesList.size}")

            rvClasses.adapter = ClassesAdapter(
                classesList,
                onClassClick = { selectedClass ->
                    val target = if (UserSession.role == "TEACHER") {
                        ActivitySpecificClassTeacher::class.java
                    } else {
                        ActivitySpecificClassStudent::class.java
                    }

                    startActivity(
                        Intent(this@ActivityClassesPage, target)
                            .putExtra(IntentKeys.EXTRA_CLASS_ID, selectedClass.id)
                    )
                },
                onClassLongClick = { classroom ->
                    if (UserSession.role == "TEACHER") {
                        showDeleteClassDialog(classroom)
                    }
                }
            )


        }
    }

    private fun showDeleteClassDialog(classroom: Classroom) {
        val input = EditText(this).apply {
            hint = "Type class name to confirm"
        }

        AlertDialog.Builder(this)
            .setTitle("Delete class")
            .setMessage(
                "This will permanently delete:\n" +
                        "- The class\n" +
                        "- All assessments\n" +
                        "- All submissions\n" +
                        "- All materials\n\n" +
                        "Type \"${classroom.name}\" to confirm."
            )
            .setView(input)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ ->
                val typed = input.text.toString()
                if (typed == classroom.name) {
                    deleteClassroom(classroom.id)
                } else {
                    Toast.makeText(
                        this,
                        "Class name does not match",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .show()
    }

    private fun deleteClassroom(classroomId: String) {
        lifecycleScope.launch {
            val success = ClassroomRepository.deleteClassroom(classroomId)
            if (success) {
                Toast.makeText(
                    this@ActivityClassesPage,
                    "Class deleted",
                    Toast.LENGTH_SHORT
                ).show()
                recreate()
            } else {
                Toast.makeText(
                    this@ActivityClassesPage,
                    "Failed to delete class",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1001 && resultCode == RESULT_OK) {
            recreate() // simplest + safe
        }
    }

}

