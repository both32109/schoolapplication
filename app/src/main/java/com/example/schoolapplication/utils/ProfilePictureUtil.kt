package com.example.schoolapplication.utils

import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.example.schoolapplication.R
import com.example.schoolapplication.models.user.Student
import com.example.schoolapplication.models.user.Teacher
import com.example.schoolapplication.models.user.UserSession

object ProfilePictureUtil {

    fun setProfilePicture(
        imageView: ImageView,
        student: Student? = null,
        teacher: Teacher? = null,
        useSessionFallback: Boolean = false
    ) {
        val url = when {
            student?.profilePicture != null -> student.profilePicture
            teacher?.profilePicture != null -> teacher.profilePicture
            useSessionFallback -> UserSession.profilePicture
            else -> null
        }

        Glide.with(imageView.context)
            .load(url)
            .skipMemoryCache(true)
            .diskCacheStrategy(DiskCacheStrategy.NONE)
            .placeholder(R.drawable.ic_default_pfp)
            .error(R.drawable.ic_default_pfp)
            .circleCrop()
            .into(imageView)
    }
}

