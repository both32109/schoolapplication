package com.example.schoolapplication.teacher

import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.adapter.ClassMaterialAdapter
import com.example.schoolapplication.models.ClassMaterial
import com.example.schoolapplication.repositories.ClassroomRepository
import com.example.schoolapplication.utils.IntentKeys
import kotlinx.coroutines.launch

class ActivityTeacher_ClassMaterial : ComponentActivity() {

    private lateinit var adapter: ClassMaterialAdapter
    private lateinit var rvMaterials: RecyclerView
    private lateinit var ivBack: ImageView
    private lateinit var classroomId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_specific_class_class_material)

        rvMaterials = findViewById(R.id.rv_materials)
        ivBack = findViewById(R.id.iv_back)

        classroomId = intent.getStringExtra(IntentKeys.EXTRA_CLASS_ID) ?: return finishWithError("No classroom ID")

        setupRecyclerView(emptyList())
        loadMaterials()

        ivBack.setOnClickListener { finish() }
    }

    private fun setupRecyclerView(materials: List<ClassMaterial>) {
        adapter = ClassMaterialAdapter(
            items = materials,
            onClick = { openMaterial(it) },
            onDelete = { material ->
                lifecycleScope.launch {
                    try {
                        ClassroomRepository.deleteMaterial(classroomId, material.id)
                        loadMaterials() // Refresh the list after deletion
                    } catch (e: Exception) {
                        Toast.makeText(this@ActivityTeacher_ClassMaterial, "Failed to delete material", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
        rvMaterials.layoutManager = LinearLayoutManager(this)
        rvMaterials.adapter = adapter
    }

    private fun loadMaterials() {
        lifecycleScope.launch {
            try {
                val materials = ClassroomRepository.getMaterials(classroomId)
                    .sortedByDescending { it.uploadDate }

                if (materials.isEmpty()) {
                    Toast.makeText(this@ActivityTeacher_ClassMaterial, "No materials available", Toast.LENGTH_SHORT).show()
                }

                adapter.updateData(materials)
            } catch (e: Exception) {
                finishWithError("Failed to load materials: ${e.message}")
            }
        }
    }

    private fun openMaterial(material: ClassMaterial) {
        // TODO: open file
    }

    private fun finishWithError(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        finish()
    }
}
