package com.example.schoolapplication.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.graphics.toColorInt
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.models.Assessment
import com.example.schoolapplication.models.Classroom
import com.example.schoolapplication.models.UserSession
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class AssessmentAdapter(
    private val assessments: MutableList<Pair<Assessment, Classroom?>>,
    private val onAssessmentClick: (Classroom?, Assessment) -> Unit
) : RecyclerView.Adapter<AssessmentAdapter.AssessmentViewHolder>() {

    inner class AssessmentViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val indicator: View = view.findViewById(R.id.vSubjectIndicator)
        val title: TextView = view.findViewById(R.id.tv_Assessment_Title)
        val submitStatus: TextView = view.findViewById(R.id.tv_submit_status)
        val classroomName: TextView = view.findViewById(R.id.tv_Classroom)
        val dueDate: TextView = view.findViewById(R.id.tv_Assessment_Due_Date)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AssessmentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_assessment, parent, false)
        return AssessmentViewHolder(view)
    }

    override fun onBindViewHolder(holder: AssessmentViewHolder, position: Int) {
        val (assessment, classroom) = assessments[position]
        val context = holder.itemView.context

        holder.title.text = assessment.title
        holder.classroomName.text = classroom?.name ?: "Class"

        val now = LocalDateTime.now()

        if (UserSession.role == "TEACHER") {
            val submitted =
                assessment.submissionCount
                    ?: assessment.submissions?.size
                    ?: 0

            val total =
                assessment.totalStudents
                    ?: classroom?.students?.size
                    ?: 0

            holder.submitStatus.text = "($submitted / $total submitted)"

            holder.submitStatus.setTextColor(
                ContextCompat.getColor(context, R.color.purple_500)
            )
        } else {
            when {
                assessment.studentSubmission != null -> {
                    holder.submitStatus.text = "(Submitted)"
                    holder.submitStatus.setTextColor(
                        ContextCompat.getColor(context, R.color.green_700)
                    )
                    holder.submitStatus.setTypeface(null, android.graphics.Typeface.BOLD)
                }

                now.isAfter(assessment.dueDate) -> {
                    holder.submitStatus.text = "(Failed to submit)"
                    holder.submitStatus.setTextColor(
                        ContextCompat.getColor(context, R.color.red_700)
                    )
                    holder.submitStatus.setTypeface(null, android.graphics.Typeface.BOLD)
                }

                else -> {
                    holder.submitStatus.text = "(Unsubmitted)"
                    holder.submitStatus.setTextColor(
                        ContextCompat.getColor(context, R.color.black)
                    )
                }
            }
        }




        holder.dueDate.text =
            "(Due: ${assessment.dueDate.format(DateTimeFormatter.ofPattern("d/M/yyyy HH:mm"))})"

        classroom?.let {
            holder.indicator.background.mutate()
                .setTint(it.color_identifier)
        }

        holder.itemView.setOnClickListener {
            onAssessmentClick(classroom, assessment)
        }
    }

    override fun getItemCount(): Int = assessments.size

    fun updateAssessment(updated: Assessment) {
        val index = assessments.indexOfFirst {
            it.first.id == updated.id
        }

        if (index != -1) {
            val classroom = assessments[index].second
            assessments[index] = updated to classroom
            notifyItemChanged(index)
        }
    }

    fun updateAssessments(newItems: MutableList<Pair<Assessment, Classroom?>>) {
        assessments.clear()
        assessments.addAll(newItems)
        notifyDataSetChanged()
    }
}
