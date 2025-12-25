package com.example.schoolapplication.teacher

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.children
import androidx.lifecycle.lifecycleScope
import com.example.schoolapplication.R
import com.example.schoolapplication.models.user.UserSession
import com.example.schoolapplication.repositories.ClassroomRepository
import android.view.View
import android.graphics.drawable.GradientDrawable
import android.view.ViewGroup
import android.widget.GridLayout
import kotlinx.coroutines.launch

class ActivityCreateClass : AppCompatActivity() {

    private var selectedColor: Int = 0xFF2196F3.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (UserSession.role != "TEACHER") {
            finish()
            return
        }

        setContentView(R.layout.activity_create_class)

        val etName = findViewById<EditText>(R.id.et_class_name)
        val btnCreate = findViewById<Button>(R.id.btn_create_class)
        val ivBack = findViewById<ImageView>(R.id.iv_back)
        val colorContainer = findViewById<GridLayout>(R.id.colorContainer)


        val colors = listOf(
            0xFF2196F3.toInt(), // Blue
            0xFF4CAF50.toInt(), // Green
            0xFFFF9800.toInt(), // Orange
            0xFFE91E63.toInt(), // Pink
            0xFF9C27B0.toInt(), // Purple
            0xFFF44336.toInt(), // Red
            0xFF009688.toInt(), // Teal
            0xFF3F51B5.toInt(), // Indigo
            0xFFFFC107.toInt(), // Amber
            0xFF00BCD4.toInt(), // Cyan
            0xFFCDDC39.toInt(), // Lime
            0xFF607D8B.toInt(), // Blue Grey
            0xFF8BC34A.toInt(), // Light Green
            0xFFFF5722.toInt(), // Deep Orange
            0xFF673AB7.toInt(), // Deep Purple
            0xFF795548.toInt()  // Brown
        )



        // Apply colors visually
        colorContainer.children.forEachIndexed { index, view ->
            val bg = view.background as GradientDrawable
            bg.setColor(colors[index])

            view.setOnClickListener {
                selectedColor = colors[index]
                highlightSelected(colorContainer, view)
            }
        }



        // default highlight
        highlightSelected(colorContainer, colorContainer.getChildAt(0))

        ivBack.setOnClickListener { finish() }

        btnCreate.setOnClickListener {
            val name = etName.text.toString().trim()

            if (name.isEmpty()) {
                etName.error = "Class name required"
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val created = ClassroomRepository.createClass(
                    name,
                    selectedColor
                )

                if (created != null) {
                    setResult(RESULT_OK)
                    finish()
                } else {
                    Toast.makeText(
                        this@ActivityCreateClass,
                        "Failed to create class",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun highlightSelected(container: ViewGroup, selected: View) {
        container.children.forEach { view ->
            view.alpha = 1f
            view.scaleX = 1f
            view.scaleY = 1f

            val bg = view.background as GradientDrawable
            bg.setStroke(0, android.graphics.Color.TRANSPARENT)
        }

        val selectedBg = selected.background as GradientDrawable
        selectedBg.setStroke(5, android.graphics.Color.BLACK)

        selected.scaleX = 1.15f
        selected.scaleY = 1.15f
    }


}
