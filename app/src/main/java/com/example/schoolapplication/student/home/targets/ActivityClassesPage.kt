package com.example.schoolapplication.student.home.targets

import android.os.Bundle
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import com.example.schoolapplication.R

class ActivityClassesPage : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_classes)

        val ivBackArrow = findViewById<ImageView>(R.id.iv_back)

        ivBackArrow.setOnClickListener { view -> finish() }
    }
}
