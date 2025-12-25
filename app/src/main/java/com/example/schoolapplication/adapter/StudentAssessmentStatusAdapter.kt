package com.example.schoolapplication.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.models.assessments.Assessment
import java.time.LocalDateTime

class StudentAssessmentStatusAdapter(
    private val onClick: (Assessment) -> Unit
) : RecyclerView.Adapter<StudentAssessmentStatusAdapter.VH>() {

    private val items = mutableListOf<Assessment>()

    fun submitList(list: List<Assessment>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.tv_title)
        val status: TextView = view.findViewById(R.id.tv_status)
        val dueDate: TextView = view.findViewById(R.id.tv_due_date)


        init {
            view.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    onClick(items[pos])
                }
            }
        }

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_student_assessment, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val assessment = items[position]
        val now = LocalDateTime.now()

        holder.title.text = assessment.title
        holder.dueDate.text =
            "Due: " + assessment.dueDate
                .format(java.time.format.DateTimeFormatter.ofPattern("d/M/yyyy HH:mm"))


        val submission = assessment.studentSubmission

        when {
            submission != null -> {
                holder.status.text = "(Submitted)"
                holder.status.setTextColor(Color.parseColor("#4CAF50"))
            }

            now.isAfter(assessment.dueDate) -> {
                holder.status.text = "(Failed to submit)"
                holder.status.setTextColor(Color.RED)
            }

            else -> {
                holder.status.text = "(Unsubmitted)"
                holder.status.setTextColor(Color.GRAY)
            }
        }
    }

    override fun getItemCount() = items.size
}
