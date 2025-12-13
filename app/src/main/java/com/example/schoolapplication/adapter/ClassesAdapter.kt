package com.example.schoolapplication.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.models.Classroom



class ClassesAdapter(
    private val classes: List<Classroom>,
    private val onClassClick: (Classroom) -> Unit
) : RecyclerView.Adapter<ClassesAdapter.ClassViewHolder>() {

    class ClassViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvClassName: TextView = itemView.findViewById(R.id.tv_Assessment_Title)
        val vSubjectIndicator: View = itemView.findViewById(R.id.vSubjectIndicator) // Colored circle
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClassViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_class, parent, false)
        return ClassViewHolder(view)
    }

    override fun onBindViewHolder(holder: ClassViewHolder, position: Int) {
        val classItem = classes[position]

        // Set class name
        holder.tvClassName.text = classItem.name

        // Set the classroom color as the background color of the subject indicator
        holder.vSubjectIndicator.setBackgroundColor(classItem.color_identifier)

        // Handle the click event for the class
        holder.itemView.setOnClickListener {
            onClassClick(classItem)
        }
    }

    override fun getItemCount(): Int = classes.size
}

