package com.example.schoolapplication.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.models.assessments.Assessment
import java.time.format.DateTimeFormatter

class AssessmentExpandableAdapter(
    private val assessments: List<Assessment>,
    private val className: String,
    private val classColor: Int,
    private val onClick: (Assessment) -> Unit
) : RecyclerView.Adapter<AssessmentExpandableAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val indicator: View = view.findViewById(R.id.vSubjectIndicator)
        val title: TextView = view.findViewById(R.id.tv_Assessment_Title)
        val status: TextView = view.findViewById(R.id.tv_submit_status)
        val classroom: TextView = view.findViewById(R.id.tv_Classroom)
        val dueDate: TextView = view.findViewById(R.id.tv_Assessment_Due_Date)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_assessment, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val assessment = assessments[position]

        holder.title.text = assessment.title
        holder.classroom.text = className
        holder.status.text =
            if (assessment.studentSubmission != null) "(Submitted)" else "(Unsubmitted)"

        holder.dueDate.text =
            "(Due: ${assessment.dueDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))})"

        holder.indicator.background.mutate().setTint(classColor)

        holder.itemView.setOnClickListener {
            onClick(assessment)
        }
    }

    override fun getItemCount(): Int = assessments.size
}
