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
import com.example.schoolapplication.models.assessments.Assessment
import com.example.schoolapplication.models.classroom.Classroom
import com.example.schoolapplication.repositories.ClassroomRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ClassesExpandableAdapter(
    private val classes: List<Classroom>,
    private val onAssessmentClick: (Classroom, Assessment) -> Unit
) : RecyclerView.Adapter<ClassesExpandableAdapter.ClassViewHolder>() {

    inner class ClassViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.tvSubjectName)
        val indicator: View = view.findViewById(R.id.vSubjectIndicator)
        val toggle: ImageView = view.findViewById(R.id.ivToggle)
        val card: View = view.findViewById(R.id.cardSubject)
        val rvAssessments: RecyclerView = view.findViewById(R.id.rv_assessments)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClassViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_class_expandable, parent, false)
        return ClassViewHolder(view)
    }

    override fun onBindViewHolder(holder: ClassViewHolder, position: Int) {
        val classroom = classes[position]

        holder.title.text = classroom.name
        holder.indicator.setBackgroundColor(classroom.color_identifier)

        // 🔑 ALWAYS set layout manager
        holder.rvAssessments.layoutManager =
            LinearLayoutManager(holder.itemView.context)

        // 🔑 IMMEDIATE UI STATE
        holder.toggle.rotation = if (classroom.isExpanded) 180f else 0f
        holder.rvAssessments.visibility =
            if (classroom.isExpanded) View.VISIBLE else View.GONE

        // 🔑 CLEAR recycled content IMMEDIATELY
        holder.rvAssessments.adapter = null

        if (classroom.isExpanded) {
            loadAssessments(holder, classroom)
        }

        holder.card.setOnClickListener {
            // Collapse all others
            classes.forEachIndexed { index, c ->
                if (c.isExpanded && c.id != classroom.id) {
                    c.isExpanded = false
                    notifyItemChanged(index)
                }
            }

            classroom.isExpanded = !classroom.isExpanded
            notifyItemChanged(position)
        }
    }

    private fun loadAssessments(holder: ClassViewHolder, classroom: Classroom) {
        val expectedClassId = classroom.id

        CoroutineScope(Dispatchers.Main).launch {
            val assessments =
                ClassroomRepository.getUnsubmittedAssessments(classroom.id)
                    .sortedBy { it.dueDate }
                    .take(3)

            // 🚨 ViewHolder reused or collapsed → ABORT
            if (!classroom.isExpanded || expectedClassId != classroom.id) return@launch

            val context = holder.itemView.context
            if (assessments.isEmpty()) {
                Toast.makeText(
                    context,
                    "No new assessments",
                    Toast.LENGTH_SHORT
                ).show()

                holder.rvAssessments.visibility = View.GONE
                return@launch
            }

            holder.rvAssessments.adapter =
                AssessmentExpandableAdapter(
                    assessments,
                    classroom.name,
                    classroom.color_identifier
                ) { assessment ->
                    onAssessmentClick(classroom, assessment)
                }
        }
    }

    override fun getItemCount(): Int = classes.size
}
