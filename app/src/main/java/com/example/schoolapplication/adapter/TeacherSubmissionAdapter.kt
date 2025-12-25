package com.example.schoolapplication.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.models.assessments.submissions.Submission

class TeacherSubmissionAdapter(
    private val submissions: MutableList<Submission>,
    private val onClick: (Submission) -> Unit
) : RecyclerView.Adapter<TeacherSubmissionAdapter.SubmissionViewHolder>() {

    inner class SubmissionViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val studentName: TextView = view.findViewById(R.id.tv_student_name)
        val status: TextView = view.findViewById(R.id.tv_status)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SubmissionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_teacher_submission, parent, false)
        return SubmissionViewHolder(view)
    }

    override fun onBindViewHolder(holder: SubmissionViewHolder, position: Int) {
        val submission = submissions[position]
        val context = holder.itemView.context

        holder.studentName.text = submission.studentName ?: "Student"

        when {
            submission.score != null -> {
                holder.status.text = "Graded (${submission.score})"
                holder.status.setTextColor(
                    ContextCompat.getColor(context, R.color.green_700)
                )
            }

            else -> {
                holder.status.text = "Submitted"
                holder.status.setTextColor(
                    ContextCompat.getColor(context, R.color.blue_700)
                )
            }
        }

        holder.itemView.setOnClickListener {
            onClick(submission)
        }
    }

    override fun getItemCount(): Int = submissions.size

    fun update(newItems: List<Submission>) {
        submissions.clear()
        submissions.addAll(newItems)
        notifyDataSetChanged()
    }
}
