package com.example.schoolapplication.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R

class AttachmentViewAdapter(
    private val items: List<String>,
    private val onClick: (String) -> Unit
) : RecyclerView.Adapter<AttachmentViewAdapter.VH>() {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val icon: ImageView = view.findViewById(R.id.attachmentIcon)
        val name: TextView = view.findViewById(R.id.attachmentName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_attachment, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val url = items[position]
        holder.name.text = url.substringAfterLast("/")
        holder.icon.setImageResource(getIconFor(url))

        holder.itemView.setOnClickListener {
            onClick(url)
        }
    }

    override fun getItemCount() = items.size

    private fun getIconFor(file: String): Int {
        return when {
            file.endsWith(".pdf") -> R.drawable.ic_pdf_file_type
            file.endsWith(".doc") || file.endsWith(".docx") -> R.drawable.ic_docx
            file.endsWith(".ppt") || file.endsWith(".pptx") -> R.drawable.ic_pptx
            file.endsWith(".jpg") || file.endsWith(".png") -> R.drawable.ic_image_file
            else -> R.drawable.ic_file_other
        }
    }
}
