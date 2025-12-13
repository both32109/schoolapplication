package com.example.schoolapplication.student.specific_class.targets

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.adapter.ClassMaterialAdapter
import com.example.schoolapplication.models.ClassMaterial
import com.example.schoolapplication.models.FileType
import com.example.schoolapplication.repositories.ClassroomRepository
import androidx.core.net.toUri

class ActivitySpecificClass_ClassMaterial : ComponentActivity() {

    private lateinit var adapter: ClassMaterialAdapter
    private lateinit var rvMaterials: RecyclerView
    private lateinit var ivBack: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_specific_class_class_material)

        rvMaterials = findViewById(R.id.rv_materials)
        ivBack = findViewById(R.id.iv_back)

        // Get classroom ID from the intent
        val classroomId = intent.getStringExtra("CLASSROOM_ID")

        if (classroomId.isNullOrBlank()) {
            finishWithError("Invalid classroom ID.")
            return
        }

        val classroom = ClassroomRepository.getClassroomById(classroomId)
        if (classroom == null) {
            finishWithError("Classroom not found.")
            return
        }

        val materials: List<ClassMaterial> = classroom.materials.sortedByDescending { it.uploadDate }

        if (materials.isEmpty()) {
            Toast.makeText(this, "No materials available.", Toast.LENGTH_SHORT).show()
        } else {
            adapter = ClassMaterialAdapter(items = materials, onClick = { openMaterial(it) }, onDelete = null)
            rvMaterials.layoutManager = LinearLayoutManager(this)
            rvMaterials.adapter = adapter
        }

        ivBack.setOnClickListener { finish() }
    }

    private fun openMaterial(material: ClassMaterial) {
        val fileUri = material.fileUrl.toUri()

        if (fileUri.scheme.isNullOrEmpty()) {
            Toast.makeText(this, "Invalid file URL.", Toast.LENGTH_SHORT).show()
            return
        }

        when (material.fileType) {
            FileType.PDF -> openPdf(fileUri)
            FileType.IMAGE -> openImage(fileUri)
            FileType.VIDEO -> openVideo(fileUri)
            else -> openFile(fileUri)
        }
    }

    private fun openPdf(fileUri: Uri) {
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(fileUri, "application/pdf")
                flags = Intent.FLAG_ACTIVITY_NO_HISTORY
            }
            startActivity(Intent.createChooser(intent, "Open PDF"))
        } catch (e: Exception) {
            Toast.makeText(this, "Error opening PDF: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openImage(fileUri: Uri) {
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(fileUri, "image/*")
                flags = Intent.FLAG_ACTIVITY_NO_HISTORY
            }
            startActivity(Intent.createChooser(intent, "Open Image"))
        } catch (e: Exception) {
            Toast.makeText(this, "Error opening image: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openVideo(fileUri: Uri) {
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(fileUri, "video/*")
                flags = Intent.FLAG_ACTIVITY_NO_HISTORY
            }
            startActivity(Intent.createChooser(intent, "Open Video"))
        } catch (e: Exception) {
            Toast.makeText(this, "Error opening video: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openFile(fileUri: Uri) {
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(fileUri, "*/*")
                flags = Intent.FLAG_ACTIVITY_NO_HISTORY
            }
            startActivity(Intent.createChooser(intent, "Open File"))
        } catch (e: Exception) {
            Toast.makeText(this, "Error opening file: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun finishWithError(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        finish()
    }
}
