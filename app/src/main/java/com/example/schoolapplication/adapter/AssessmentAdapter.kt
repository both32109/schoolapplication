package com.example.schoolapplication.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.models.Assessment
import com.example.schoolapplication.models.Classroom
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class AssessmentAdapter(
    private var assessments: MutableList<Pair<Assessment, Classroom?>>,
    private val onAssessmentClick: (Classroom?, Assessment) -> Unit
) : RecyclerView.Adapter<AssessmentAdapter.AssessmentViewHolder>() {

    class AssessmentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tv_Assessment_Title)
        val tvStatus: TextView = itemView.findViewById(R.id.tv_submit_status)
        val tvClassroom: TextView = itemView.findViewById(R.id.tv_Classroom)
        val tvDueDate: TextView = itemView.findViewById(R.id.tv_Assessment_Due_Date)
        val vClassColor: View = itemView.findViewById(R.id.vSubjectIndicator) // new
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AssessmentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_assessment, parent, false)
        return AssessmentViewHolder(view)
    }

    override fun onBindViewHolder(holder: AssessmentViewHolder, position: Int) {
        val (assessment, classroom) = assessments[position]
        holder.tvTitle.text = assessment.title
        holder.tvClassroom.text = classroom?.name ?: "Class"

        // Dynamically set the color of the circle
        classroom?.let {
            // Get the drawable (circle shape)
            val drawable = ContextCompat.getDrawable(holder.itemView.context, R.drawable.ic_subject_circle_shape)

            // Set the tint color to the classroom's color
            drawable?.setTint(it.color_identifier)  // Apply color dynamically

            // Set the drawable with the new tint as the background
            holder.vClassColor.background = drawable
        }

        // Compute status
        val now = LocalDateTime.now()
        val status = when {
            assessment.studentSubmission != null -> "(Submitted)"
            assessment.dueDate.isBefore(now) -> "(Failed)"
            else -> "(Unsubmitted)"
        }
        holder.tvStatus.text = status

        holder.tvDueDate.text =
            "(Due: ${assessment.dueDate.format(DateTimeFormatter.ofPattern("MMM dd yyyy, HH:mm"))})"

        holder.itemView.setOnClickListener {
            onAssessmentClick(classroom, assessment)
        }
    }


    override fun getItemCount(): Int = assessments.size

    fun updateAssessments(newList: List<Pair<Assessment, Classroom?>>) {
        assessments.clear()
        assessments.addAll(newList)
        notifyDataSetChanged()
    }

    fun removeAssessment(assessment: Assessment) {
        val index = assessments.indexOfFirst { it.first.id == assessment.id }
        if (index >= 0) {
            assessments.removeAt(index)
            notifyItemRemoved(index)
        }
    }
}
