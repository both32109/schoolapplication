package com.example.schoolapplication.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.models.classroom.Classroom



class ClassesAdapter(
    private val classes: List<Classroom>,
    private val onClassClick: (Classroom) -> Unit,
    private val onClassLongClick: (Classroom) -> Unit
) : RecyclerView.Adapter<ClassesAdapter.ClassViewHolder>()
 {

    class ClassViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvClassName: TextView = itemView.findViewById(R.id.tv_class_name)
        val vSubjectIndicator: View = itemView.findViewById(R.id.vSubjectIndicator)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClassViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_class, parent, false)
        return ClassViewHolder(view)
    }

     override fun onBindViewHolder(holder: ClassViewHolder, position: Int) {
         val classItem = classes[position]

         holder.tvClassName.text = classItem.name
         holder.vSubjectIndicator.setBackgroundColor(classItem.color_identifier)

         holder.itemView.setOnClickListener {
             onClassClick(classItem)
         }

         holder.itemView.setOnLongClickListener {
             onClassLongClick(classItem)
             true
         }
     }


     override fun getItemCount(): Int = classes.size
}

