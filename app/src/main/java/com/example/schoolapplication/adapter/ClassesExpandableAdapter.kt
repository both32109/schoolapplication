package com.example.schoolapplication.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.models.Assessment
import com.example.schoolapplication.models.Classroom

class ClassesExpandableAdapter(
    private val classes: List<Classroom>,
    private val onAssessmentClick: (Classroom, Assessment) -> Unit
) : RecyclerView.Adapter<ClassesExpandableAdapter.ClassViewHolder>() {

    class ClassViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvSubjectName: TextView = itemView.findViewById(R.id.tvSubjectName)
        val ivToggle: ImageView = itemView.findViewById(R.id.ivToggle)
        val rvAssessments: RecyclerView = itemView.findViewById(R.id.rv_assessments)
        val vSubjectIndicator: View = itemView.findViewById(R.id.vSubjectIndicator) // Colored circle
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClassViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_class_expandable, parent, false)
        return ClassViewHolder(view)
    }

    override fun onBindViewHolder(holder: ClassViewHolder, position: Int) {
        val classItem = classes[position]

        holder.tvSubjectName.text = classItem.name

        // Set the classroom color as the background color of the subject indicator
        holder.vSubjectIndicator.setBackgroundColor(classItem.color_identifier)

        // Handle visibility of assessments
        holder.rvAssessments.visibility = if (classItem.isExpanded) View.VISIBLE else View.GONE

        holder.ivToggle.setImageResource(
            if (classItem.isExpanded) R.drawable.ic_minus else R.drawable.ic_expand_35
        )

        // Set up assessments RecyclerView
        val unsubmitted = classItem.assessments
            .filter { it.studentSubmission == null }
            .sortedByDescending { it.dueDate }
            .take(3)

        holder.rvAssessments.layoutManager = LinearLayoutManager(holder.itemView.context)
        holder.rvAssessments.adapter = AssessmentAdapter(
            unsubmitted.map { it to classItem }.toMutableList()
        ) { _, assessment ->
            onAssessmentClick(classItem, assessment)
        }

        // Toggle expand functionality
        holder.ivToggle.setOnClickListener {
            if (unsubmitted.isEmpty()) {
                Toast.makeText(
                    holder.itemView.context,
                    "There are no new assessments",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                classItem.isExpanded = !classItem.isExpanded
                notifyItemChanged(position)
            }
        }

        holder.tvSubjectName.setOnClickListener {
            if (unsubmitted.isEmpty()) {
                Toast.makeText(
                    holder.itemView.context,
                    "There are no new assessments",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                classItem.isExpanded = !classItem.isExpanded
                notifyItemChanged(position)
            }
        }
    }

    override fun getItemCount(): Int = classes.size
}

