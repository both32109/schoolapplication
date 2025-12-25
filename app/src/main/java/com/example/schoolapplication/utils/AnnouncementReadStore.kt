package com.example.schoolapplication.utils

import android.content.Context
import com.example.schoolapplication.models.user.UserSession

object AnnouncementReadStore {

    private fun prefs(context: Context) =
        context.getSharedPreferences(
            "announcement_reads_${UserSession.userId}",
            Context.MODE_PRIVATE
        )

    fun getReadIds(context: Context): Set<String> {
        return prefs(context)
            .getStringSet("read_ids", emptySet())
            ?: emptySet()
    }

    fun markAsRead(context: Context, announcementId: String) {
        val p = prefs(context)
        val current =
            p.getStringSet("read_ids", mutableSetOf())
                ?.toMutableSet()
                ?: mutableSetOf()

        current.add(announcementId)
        p.edit().putStringSet("read_ids", current).apply()
    }

    fun markAllAsRead(context: Context, ids: List<String>) {
        prefs(context)
            .edit()
            .putStringSet("read_ids", ids.toSet())
            .apply()
    }
}

