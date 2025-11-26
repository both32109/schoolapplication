package com.example.schoolapplication.ui.announcements

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.schoolapplication.R
import com.example.schoolapplication.model.Announcement
import com.example.schoolapplication.model.AnnouncementListItem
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
        private val dateView = itemView.findViewById<TextView>(R.id.dateTitle)

        fun bind(date: java.time.LocalDate) {
            dateView.text = date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        }
    }

    class AnnouncementVH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val title = itemView.findViewById<TextView>(R.id.title)
        private val subtitle = itemView.findViewById<TextView>(R.id.subtitle)
        private val time = itemView.findViewById<TextView>(R.id.time)
        private val dot = itemView.findViewById<View>(R.id.colorDot)

        fun bind(a: Announcement) {
            title.text = a.title
            subtitle.text = "${a.className} (${a.category.name})"
            time.text = a.time.format(DateTimeFormatter.ofPattern("HH:mm"))
            dot.backgroundTintList = ColorStateList.valueOf(a.colorIdentifier)
        }
    }
}
