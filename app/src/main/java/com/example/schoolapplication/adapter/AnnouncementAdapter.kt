package com.example.schoolapplication.adapter

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.models.Announcement
import com.example.schoolapplication.models.AnnouncementCategory
import com.example.schoolapplication.models.AnnouncementListItem
import com.example.schoolapplication.models.UserSession
import com.example.schoolapplication.teacher.ActivityAssessmentOverview
import com.example.schoolapplication.universal.classmaterials.ActivitySpecificClass_ClassMaterial
import com.example.schoolapplication.universal.assessments.ActivitySpecificAssessment
import com.example.schoolapplication.utils.AnnouncementReadStore
import com.example.schoolapplication.utils.IntentKeys
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class AnnouncementAdapter(private val items: List<AnnouncementListItem>) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val TYPE_DATE = 0
    private val TYPE_ITEM = 1

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is AnnouncementListItem.DateHeader -> TYPE_DATE
            is AnnouncementListItem.AnnouncementEntry -> TYPE_ITEM
        }
    }

    override fun getItemCount() = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            TYPE_DATE -> {
                val v = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_date_header, parent, false)
                DateHeaderVH(v)
            }
            else -> {
                val v = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_announcement_list, parent, false)
                AnnouncementVH(v)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is AnnouncementListItem.DateHeader ->
                (holder as DateHeaderVH).bind(item.date)

            is AnnouncementListItem.AnnouncementEntry ->
                (holder as AnnouncementVH).bind(item.announcement)
        }
    }

    class DateHeaderVH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val dateView: TextView = itemView.findViewById(R.id.dateTitle)

        fun bind(date: LocalDate) {
            dateView.text = date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        }
    }

    class AnnouncementVH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val title: TextView = itemView.findViewById(R.id.title)
        private val subtitle: TextView = itemView.findViewById(R.id.subtitle)
        private val time: TextView = itemView.findViewById(R.id.time)
        private val dot: View = itemView.findViewById(R.id.vSubjectIndicator)

        fun bind(a: Announcement) {
            val context = itemView.context

            title.text = a.title
            subtitle.text = "${a.className} (${a.category.name})"
            time.text = a.time.format(DateTimeFormatter.ofPattern("HH:mm"))
            dot.backgroundTintList = ColorStateList.valueOf(a.colorIdentifier)

            if (a.isRead) {
                title.setTextColor(context.getColor(R.color.black))
                title.setTypeface(null, android.graphics.Typeface.NORMAL)
                title.alpha = 0.9f
            } else {
                title.setTextColor(context.getColor(R.color.blue_700))
                title.setTypeface(null, android.graphics.Typeface.BOLD)
                title.alpha = 1f
            }

            itemView.setOnClickListener {
                AnnouncementReadStore.markAsRead(
                    context,
                    a.id
                )
                a.isRead = true
                notifyReadVisual(context)

                val intent = when (a.category) {

                    AnnouncementCategory.SUBMISSION -> {
                        if (UserSession.role != "TEACHER") return@setOnClickListener

                        Intent(context, ActivitySpecificAssessment::class.java).apply {
                            putExtra(IntentKeys.EXTRA_CLASS_ID, a.classId)
                            putExtra(IntentKeys.EXTRA_ASSESSMENT_ID, a.assessmentId)
                            putExtra(IntentKeys.EXTRA_SUBMISSION_ID, a.submissionId)
                            putExtra(IntentKeys.EXTRA_STUDENT_ID, a.studentId)

                            putExtra(IntentKeys.EXTRA_READ_ONLY, true)
                        }
                    }

                    AnnouncementCategory.GRADED,
                    AnnouncementCategory.ASSIGNMENT,
                    AnnouncementCategory.QUIZ,
                    AnnouncementCategory.MIDTERM_EXAM,
                    AnnouncementCategory.FINAL_EXAM -> {
                        Intent(context, ActivitySpecificAssessment::class.java).apply {
                            putExtra(IntentKeys.EXTRA_CLASS_ID, a.classId)
                            putExtra(IntentKeys.EXTRA_ASSESSMENT_ID, a.assessmentId)
                        }
                    }

                    AnnouncementCategory.CLASS_MATERIAL -> {
                        Intent(context, ActivitySpecificClass_ClassMaterial::class.java).apply {
                            putExtra(IntentKeys.EXTRA_CLASS_ID, a.classId)
                        }
                    }
                }


                context.startActivity(intent)
            }
        }

        private fun notifyReadVisual(context: Context) {
            title.setTextColor(context.getColor(R.color.black))
            title.setTypeface(null, android.graphics.Typeface.NORMAL)
            title.alpha = 0.9f
        }
    }

}
