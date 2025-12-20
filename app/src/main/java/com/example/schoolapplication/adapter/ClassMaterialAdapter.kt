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
    private var items: List<ClassMaterial>,
    private val onClick: (ClassMaterial) -> Unit,
    private val onDelete: ((ClassMaterial) -> Unit)? = null
) : RecyclerView.Adapter<ClassMaterialAdapter.MaterialViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MaterialViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_class_material, parent, false)
        return MaterialViewHolder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: MaterialViewHolder, position: Int) {
        holder.bind(items[position], onClick, onDelete)
    }

    fun updateData(newItems: List<ClassMaterial>) {
        items = newItems
        notifyDataSetChanged()
    }

    class MaterialViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        private val icon: ImageView = itemView.findViewById(R.id.fileIcon)
        private val title: TextView = itemView.findViewById(R.id.fileTitle)
        private val deleteBtn: ImageView = itemView.findViewById(R.id.removeFileBtn)

        /**
         * Truncate filename while ALWAYS keeping extension visible
         * Example:
         * Very_Long_File_Name_That_Is_Crazy_Long.pdf
         * -> Very_Long_File_Name_That....pdf
         */
        private fun formatFileName(filename: String): String {
            val maxBaseLength = 22

            val dotIndex = filename.lastIndexOf('.')
            if (dotIndex <= 0 || dotIndex == filename.length - 1) {
                // No extension or invalid format
                return filename.take(maxBaseLength) +
                        if (filename.length > maxBaseLength) "..." else ""
            }

            val base = filename.substring(0, dotIndex)
            val extension = filename.substring(dotIndex)

            return if (base.length > maxBaseLength) {
                base.take(maxBaseLength) + "..." + extension
            } else {
                filename
            }
        }

        fun bind(
            material: ClassMaterial,
            onClick: (ClassMaterial) -> Unit,
            onDelete: ((ClassMaterial) -> Unit)?
        ) {
            // ---------- Title ----------
            title.text = formatFileName(material.title)
            title.isSelected = true // allows marquee if you enable it later

            // ---------- Icon ----------
            val iconRes = when (material.fileType) {
                FileType.PDF -> R.drawable.ic_pdf_file_type
                FileType.PPTX -> R.drawable.ic_pptx
                FileType.DOCX -> R.drawable.ic_docx
                FileType.IMAGE -> R.drawable.ic_image_file
                FileType.VIDEO -> R.drawable.ic_video_file
                else -> R.drawable.ic_file_other
            }
            icon.setImageResource(iconRes)
            icon.contentDescription = material.fileType.name

            // ---------- Click ----------
            itemView.setOnClickListener { onClick(material) }

            // ---------- Delete (Teacher only) ----------
            if (onDelete != null) {
                deleteBtn.visibility = View.VISIBLE
                deleteBtn.contentDescription = "Delete material"
                deleteBtn.setOnClickListener {
                    onDelete(material)
                }
            } else {
                deleteBtn.visibility = View.GONE
                deleteBtn.setOnClickListener(null)
            }
        }
    }
}
