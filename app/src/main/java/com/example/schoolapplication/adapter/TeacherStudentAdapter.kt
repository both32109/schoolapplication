package com.example.schoolapplication.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.models.user.Student

class TeacherStudentAdapter(
    private val onClick: (Student) -> Unit,
    private val onLongClick: (Student) -> Unit
) : RecyclerView.Adapter<TeacherStudentAdapter.VH>() {

    private val items = mutableListOf<Student>()

    fun submitList(newItems: List<Student>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tv_student_name)

        init {
            view.setOnClickListener {
                onClick(items[bindingAdapterPosition])
            }
            view.setOnLongClickListener {
                onLongClick(items[bindingAdapterPosition])
                true
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_student, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val student = items[position]
        holder.name.text = student.name
    }


    override fun getItemCount() = items.size
}
