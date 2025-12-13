package com.example.schoolapplication.utils

import android.widget.ImageView
import com.example.schoolapplication.R
import com.example.schoolapplication.models.Student
import com.example.schoolapplication.models.Teacher
import com.squareup.picasso.Picasso

object ProfilePictureUtil {
    // Load profile picture into the ImageView
    fun setProfilePicture(
        imageView: ImageView,
        student: Student? = null,
        teacher: Teacher? = null
    ) {
        // Check if the student or teacher has a profile picture
        val profilePictureUri = student?.profilePicture ?: teacher?.profilePicture

        if (profilePictureUri != null) {
            if (profilePictureUri.startsWith("drawable://")) {
                // Load from drawable resource
                val resId = profilePictureUri.removePrefix("drawable://").toInt()
                imageView.setImageResource(resId)
            } else {
                // Load from URL
                Picasso.get()
                    .load(profilePictureUri)
                    .into(imageView)
            }
        } else {
            val defaultImage = if (teacher != null) R.drawable.ic_default_pfp else R.drawable.ic_default_pfp
            imageView.setImageResource(defaultImage)
        }

    }
}
