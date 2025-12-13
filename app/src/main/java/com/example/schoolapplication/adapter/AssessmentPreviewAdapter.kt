package com.example.schoolapplication.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.models.Assessment
import java.time.format.DateTimeFormatter

class AssessmentPreviewAdapter(
    private val assessments: List<Assessment>,
    private val onItemClick: (Assessment) -> Unit
) : RecyclerView.Adapter<AssessmentPreviewAdapter.AssessmentViewHolder>() {

    class AssessmentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tv_Assessment_Title)
        val tvStatus: TextView = itemView.findViewById(R.id.tv_submit_status)
        val tvClassroom: TextView = itemView.findViewById(R.id.tv_Classroom)
        val tvDueDate: TextView = itemView.findViewById(R.id.tv_Assessment_Due_Date)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AssessmentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_assessment, parent, false)
        return AssessmentViewHolder(view)
    }

    override fun onBindViewHolder(holder: AssessmentViewHolder, position: Int) {
        val assessment = assessments[position]

        holder.tvTitle.text = assessment.title

        // Submission status
        val isSubmitted = assessment.studentSubmission != null
        holder.tvStatus.text = if (isSubmitted) "(Submitted)" else "(Unsubmitted)"

        // Classroom name (if you want to show, otherwise you can remove)
        holder.tvClassroom.text = assessment.type.name // or set real classroom if you have reference

        // Due date formatting
        val formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm")
        holder.tvDueDate.text = "(Due: ${assessment.dueDate.format(formatter)})"

        holder.itemView.setOnClickListener {
            onItemClick(assessment)
        }
    }

    override fun getItemCount(): Int = assessments.size
}
