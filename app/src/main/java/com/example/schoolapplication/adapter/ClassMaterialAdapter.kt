package com.example.schoolapplication.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.models.ClassMaterial
import com.example.schoolapplication.models.FileType

class ClassMaterialAdapter(
    private val items: List<ClassMaterial>,
    private val onClick: (ClassMaterial) -> Unit,
    private val onDelete: ((ClassMaterial) -> Unit)? = null
) : RecyclerView.Adapter<ClassMaterialAdapter.MaterialViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MaterialViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_class_material, parent, false)
        return MaterialViewHolder(view)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: MaterialViewHolder, position: Int) {
        holder.bind(items[position], onClick, onDelete)
    }

    class MaterialViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val icon: ImageView = itemView.findViewById(R.id.fileIcon)
        private val title: TextView = itemView.findViewById(R.id.fileTitle)
        private val deleteBtn: ImageView = itemView.findViewById(R.id.removeFileBtn)

        fun bind(material: ClassMaterial, onClick: (ClassMaterial) -> Unit, onDelete: ((ClassMaterial) -> Unit)?) {
            title.text = material.title
            val iconRes = when (material.fileType) {
                FileType.PDF -> R.drawable.ic_pdf_file_type
                FileType.PPTX -> R.drawable.ic_pptx
                FileType.DOCX -> R.drawable.ic_docx
                FileType.IMAGE -> R.drawable.ic_image_file
                FileType.VIDEO -> R.drawable.ic_video_file
                else -> R.drawable.ic_file_other
            }
            icon.setImageResource(iconRes)
            itemView.setOnClickListener { onClick(material) }

            if (onDelete != null) {
                deleteBtn.visibility = View.VISIBLE
                deleteBtn.setOnClickListener { onDelete(material) }
            } else {
                deleteBtn.visibility = View.GONE
            }
        }
    }
}
