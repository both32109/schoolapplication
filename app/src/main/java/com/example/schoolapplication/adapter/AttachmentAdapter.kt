package com.example.schoolapplication.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R

class AttachmentAdapter(
    private val items: MutableList<Uri>,
    private val onRemoveClick: (Uri) -> Unit,
    private val onOpenClick: (Uri) -> Unit
) : RecyclerView.Adapter<AttachmentAdapter.AttachmentViewHolder>() {

    class AttachmentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val icon: ImageView = itemView.findViewById(R.id.attachmentIcon)
        val name: TextView = itemView.findViewById(R.id.attachmentName)
        val remove: ImageView = itemView.findViewById(R.id.removeAttachment)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AttachmentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_attachment, parent, false)
        return AttachmentViewHolder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: AttachmentViewHolder, position: Int) {
        val uri = items[position]

        holder.name.text = uri.lastPathSegment ?: "File"
        holder.icon.setImageResource(getIconFor(uri.toString()))

        holder.remove.setOnClickListener {
            onRemoveClick(uri)
        }

        // 🔥 THIS IS THE KEY LINE
        holder.itemView.setOnClickListener {
            onOpenClick(uri)
        }
    }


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
