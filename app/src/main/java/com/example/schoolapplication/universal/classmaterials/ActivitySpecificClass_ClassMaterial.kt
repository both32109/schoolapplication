package com.example.schoolapplication.universal.classmaterials

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.adapter.ClassMaterialAdapter
import com.example.schoolapplication.models.classmaterial.ClassMaterial
import com.example.schoolapplication.models.assessments.FileType
import com.example.schoolapplication.models.user.UserSession
import com.example.schoolapplication.repositories.ClassroomRepository
import com.example.schoolapplication.utils.IntentKeys
import kotlinx.coroutines.launch

class ActivitySpecificClass_ClassMaterial : ComponentActivity() {

    private lateinit var adapter: ClassMaterialAdapter
    private lateinit var rvMaterials: RecyclerView
    private lateinit var ivBack: ImageView
    private lateinit var fabAddMaterial: View

    private lateinit var classroomId: String
    private val isTeacher: Boolean
        get() = UserSession.role == "TEACHER"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_specific_class_class_material)

        rvMaterials = findViewById(R.id.rv_materials)
        ivBack = findViewById(R.id.iv_back)
        fabAddMaterial = findViewById(R.id.fab_add_material)

        classroomId = intent.getStringExtra(IntentKeys.EXTRA_CLASS_ID)
            ?: return finishWithError("Invalid classroom ID")

        // Role-based UI
        fabAddMaterial.visibility = if (isTeacher) View.VISIBLE else View.GONE

        setupRecyclerView()
        loadMaterials()

        fabAddMaterial.setOnClickListener {
            filePickerLauncher.launch(arrayOf("*/*"))
        }

        ivBack.setOnClickListener { finish() }
    }

    /* --------------------------------------------------
       FILE PICKER
     -------------------------------------------------- */

    private val filePickerLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri?.let { handleSelectedFile(it) }
        }

    /* --------------------------------------------------
       RECYCLER VIEW
     -------------------------------------------------- */

    private fun setupRecyclerView() {
        adapter = ClassMaterialAdapter(
            items = emptyList(),
            onClick = { openMaterial(it) },
            onDelete = if (isTeacher) { material ->
                deleteMaterial(material)
            } else null
        )

        rvMaterials.layoutManager = LinearLayoutManager(this)
        rvMaterials.adapter = adapter
    }

    /* --------------------------------------------------
       LOAD MATERIALS
     -------------------------------------------------- */

    private fun loadMaterials() {
        lifecycleScope.launch {
            try {
                val materials = ClassroomRepository
                    .getMaterials(classroomId)
                    .sortedByDescending { it.uploadDate }

                adapter.updateData(materials)
            } catch (e: Exception) {
                finishWithError("Failed to load materials")
            }
        }
    }

    /* --------------------------------------------------
       ADD MATERIAL (TEACHER)
     -------------------------------------------------- */

    private fun handleSelectedFile(uri: Uri) {
        // SAF persistence
        contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION
        )

        val fileType = detectFileType(uri)

        lifecycleScope.launch {
            try {
                ClassroomRepository.uploadMaterial(
                    classroomId = classroomId,
                    uri = uri,
                    title = "Material (${fileType.name})",
                    fileType = fileType,
                    context = this@ActivitySpecificClass_ClassMaterial
                )
                Toast.makeText(this@ActivitySpecificClass_ClassMaterial, "Upload successful", Toast.LENGTH_SHORT).show()

                loadMaterials()
            } catch (e: Exception) {
                Toast.makeText(this@ActivitySpecificClass_ClassMaterial, "Upload failed", Toast.LENGTH_SHORT).show()
            }
        }
    }


    private fun detectFileType(uri: Uri): FileType {
        val mime = contentResolver.getType(uri) ?: return FileType.OTHER

        return when {
            mime == "application/pdf" ->
                FileType.PDF

            mime == "application/vnd.ms-powerpoint" ||
                    mime == "application/vnd.openxmlformats-officedocument.presentationml.presentation" ->
                FileType.PPTX

            mime == "application/msword" ||
                    mime == "application/vnd.openxmlformats-officedocument.wordprocessingml.document" ->
                FileType.DOCX

            mime.startsWith("image/") ->
                FileType.IMAGE

            mime.startsWith("video/") ->
                FileType.VIDEO

            else ->
                FileType.OTHER
        }
    }

    /* --------------------------------------------------
       DELETE MATERIAL (TEACHER)
     -------------------------------------------------- */

    private fun deleteMaterial(material: ClassMaterial) {
        lifecycleScope.launch {
            try {
                ClassroomRepository.deleteMaterial(classroomId, material.id)
                Toast.makeText(this@ActivitySpecificClass_ClassMaterial, "Delete successful", Toast.LENGTH_SHORT).show()

                loadMaterials()
            } catch (e: Exception) {
                Toast.makeText(
                    this@ActivitySpecificClass_ClassMaterial,
                    "Failed to delete material",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    /* --------------------------------------------------
       OPEN MATERIAL
     -------------------------------------------------- */

    private fun openMaterial(material: ClassMaterial) {
        val uri = material.fileUrl.toUri()

        if (uri.scheme.isNullOrEmpty()) {
            Toast.makeText(this, "Invalid file URL", Toast.LENGTH_SHORT).show()
            return
        }

        val mimeType = when (material.fileType) {
            FileType.PDF -> "application/pdf"
            FileType.IMAGE -> "image/*"
            FileType.VIDEO -> "video/*"
            FileType.PPTX,
            FileType.DOCX,
            FileType.OTHER -> "*/*"
        }

        try {
            startActivity(
                Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, mimeType)
                    flags = Intent.FLAG_ACTIVITY_NO_HISTORY
                }
            )
        } catch (e: Exception) {
            Toast.makeText(this, "No app to open this file", Toast.LENGTH_SHORT).show()
        }
    }

    /* --------------------------------------------------
       ERROR
     -------------------------------------------------- */

    private fun finishWithError(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        finish()
    }
}
