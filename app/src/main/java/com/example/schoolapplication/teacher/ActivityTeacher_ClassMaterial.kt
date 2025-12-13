package com.example.schoolapplication.teacher

import android.os.Bundle
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.adapter.ClassMaterialAdapter
import com.example.schoolapplication.models.ClassMaterial
import com.example.schoolapplication.repositories.ClassroomRepository

class ActivityTeacher_ClassMaterial : ComponentActivity() {

    private lateinit var adapter: ClassMaterialAdapter
    private lateinit var rvMaterials: RecyclerView
    private lateinit var ivBack: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_specific_class_class_material)

        rvMaterials = findViewById(R.id.rv_materials)
        ivBack = findViewById(R.id.iv_back)

        ClassroomRepository.populateMockData()

        val classroomId = intent.getStringExtra("CLASSROOM_ID") ?: "c1"

        val classroom = ClassroomRepository.getClassroomById(classroomId)
            ?: return finishWithError("Classroom not found")

        val materials: List<ClassMaterial> = classroom.materials.sortedByDescending { it.uploadDate }

        adapter = ClassMaterialAdapter(
            items = materials,
            onClick = { openMaterial(it) },
            onDelete = { ClassroomRepository.deleteMaterial(classroomId, it.id); rvMaterials.adapter?.notifyDataSetChanged() }
        )

        rvMaterials.layoutManager = LinearLayoutManager(this)
        rvMaterials.adapter = adapter

        ivBack.setOnClickListener { finish() }
    }

    private fun openMaterial(material: ClassMaterial) {
        // TODO: open file
    }

    private fun finishWithError(msg: String) {
        android.widget.Toast.makeText(this, msg, android.widget.Toast.LENGTH_SHORT).show()
        finish()
    }
}
