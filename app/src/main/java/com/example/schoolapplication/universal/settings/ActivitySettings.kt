package com.example.schoolapplication.universal.settings

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.schoolapplication.R
import com.example.schoolapplication.auth.ActivityWelcome
import com.example.schoolapplication.models.user.UserSession
import com.example.schoolapplication.network.RetrofitClient
import com.example.schoolapplication.repositories.AuthRepository
import com.example.schoolapplication.repositories.ClassroomRepository
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class ActivitySettings : AppCompatActivity() {

    private var isEditMode = false
    private lateinit var ivProfile: ImageView


    private val pickImage =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri ?: return@registerForActivityResult
            uploadProfilePicture(uri)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val tilPassword = findViewById<TextInputLayout>(R.id.til_password)


        val btnBack = findViewById<ImageView>(R.id.btn_back)
        val btnEdit = findViewById<ImageView>(R.id.btn_edit)

        val etName = findViewById<EditText>(R.id.et_name)
        val etEmail = findViewById<EditText>(R.id.et_email)
        val etPassword = findViewById<EditText>(R.id.et_password)

        val tvPasswordLabel = findViewById<TextView>(R.id.tv_password_label)
        val tvTapToChange = findViewById<TextView>(R.id.tv_change_picture)

        val btnSave = findViewById<Button>(R.id.btn_save)
        ivProfile = findViewById(R.id.iv_profile_picture)

        Glide.with(this)
            .load(UserSession.profilePicture)
            .placeholder(R.drawable.ic_default_pfp)
            .error(R.drawable.ic_default_pfp)
            .circleCrop()
            .into(ivProfile)

        // Fill data
        etName.setText(UserSession.userName ?: "")
        etEmail.setText(UserSession.email ?: "")

        setReadOnlyMode(
            etName, etEmail, tilPassword, etPassword,
            tvPasswordLabel, btnSave, tvTapToChange
        )

        btnBack.setOnClickListener { finish() }

        btnEdit.setOnClickListener {
            isEditMode = !isEditMode
            if (isEditMode) {
                setEditMode(
                    etName, etEmail, tilPassword, etPassword,
                    tvPasswordLabel, btnSave, tvTapToChange
                )
            } else {
                setReadOnlyMode(
                    etName, etEmail, tilPassword, etPassword,
                    tvPasswordLabel, btnSave, tvTapToChange
                )
            }
        }

        // 🔐 Password verification flow
        etPassword.setOnClickListener {
            if (isEditMode && !etPassword.isFocusable) {
                showPasswordVerificationDialog {
                    etPassword.apply {
                        isFocusable = true
                        isFocusableInTouchMode = true
                        requestFocus()
                    }
                    tilPassword.endIconMode =
                        TextInputLayout.END_ICON_PASSWORD_TOGGLE
                }
            }
        }



        ivProfile.setOnClickListener {
            if (isEditMode) pickImage.launch("image/*")
        }


        findViewById<Button>(R.id.btn_logout).setOnClickListener {
            UserSession.userId = null
            UserSession.role = null
            UserSession.userName = null

            val intent = Intent(this, ActivityWelcome::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        btnSave.setOnClickListener {
            lifecycleScope.launch {
                try {
                    val name = etName.text.toString().trim()
                    val email = etEmail.text.toString().trim()
                    val password = etPassword.text.toString().trim()

                    if (name.isEmpty() || email.isEmpty()) {
                        Toast.makeText(
                            this@ActivitySettings,
                            "Name and email cannot be empty",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@launch
                    }

                    ClassroomRepository.updateProfile(
                        name = name,
                        email = email,
                        password = password.ifBlank { null }
                    )

                    // update session
                    UserSession.userName = name
                    UserSession.email = email

                    Toast.makeText(
                        this@ActivitySettings,
                        "Profile updated",
                        Toast.LENGTH_SHORT
                    ).show()

                    isEditMode = false
                    setReadOnlyMode(
                        etName,
                        etEmail,
                        tilPassword,
                        etPassword,
                        tvPasswordLabel,
                        btnSave,
                        tvTapToChange
                    )

                } catch (e: Exception) {
                    Toast.makeText(
                        this@ActivitySettings,
                        "Failed to save changes",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }


    }

    private fun uploadProfilePicture(uri: Uri) {
        lifecycleScope.launch {
            val input = contentResolver.openInputStream(uri)!!.readBytes()
            val body = input.toRequestBody("image/*".toMediaType())

            val part = MultipartBody.Part.createFormData(
                "file",
                "profile.jpg",
                body
            )

            val res = RetrofitClient.api.uploadProfilePicture(
                UserSession.userId!!,
                part,
                UserSession.role!!.toRequestBody("text/plain".toMediaType())
            )

            val newUrl = res["profilePicture"]
                ?: throw IllegalStateException("Profile picture URL missing from response")

            UserSession.profilePicture = newUrl

            if (UserSession.role == "STUDENT") {
                ClassroomRepository.updateCurrentStudentProfilePicture(newUrl)
            }

            Glide.with(this@ActivitySettings)
                .load(UserSession.profilePicture)
                .placeholder(R.drawable.ic_default_pfp)
                .error(R.drawable.ic_default_pfp)
                .circleCrop()
                .into(ivProfile)
        }
    }

    // ===============================
    // MODES
    // ===============================

    private fun setReadOnlyMode(
        etName: EditText,
        etEmail: EditText,
        tilPassword: TextInputLayout,
        etPassword: EditText,
        tvPasswordLabel: TextView,
        btnSave: Button,
        tvTapToChange: TextView
    ) {
        etName.isEnabled = false
        etEmail.isEnabled = false

        etPassword.setText("")
        etPassword.isEnabled = false
        etPassword.isFocusable = false
        etPassword.isFocusableInTouchMode = false

        tilPassword.visibility = View.GONE
        tilPassword.endIconMode = TextInputLayout.END_ICON_NONE

        tvPasswordLabel.visibility = View.GONE
        btnSave.visibility = View.GONE
        tvTapToChange.visibility = View.GONE
    }



    private fun setEditMode(
        etName: EditText,
        etEmail: EditText,
        tilPassword: TextInputLayout,
        etPassword: EditText,
        tvPasswordLabel: TextView,
        btnSave: Button,
        tvTapToChange: TextView
    ) {
        // NAME
        etName.isEnabled = true
        etName.isFocusableInTouchMode = true

        // EMAIL
        etEmail.isEnabled = true
        etEmail.isFocusableInTouchMode = true

        // PASSWORD (locked but clickable)
        tvPasswordLabel.visibility = View.VISIBLE
        tilPassword.visibility = View.VISIBLE
        tilPassword.endIconMode = TextInputLayout.END_ICON_NONE

        etPassword.apply {
            setText("")
            isEnabled = true
            isClickable = true
            isFocusable = false
            isFocusableInTouchMode = false
            isCursorVisible = false
        }

        btnSave.visibility = View.VISIBLE
        tvTapToChange.visibility = View.VISIBLE
    }


    // ===============================
    // PASSWORD VERIFICATION
    // ===============================

    private fun showPasswordVerificationDialog(
        onVerified: () -> Unit
    ) {
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            hint = "Current password"
        }

        AlertDialog.Builder(this)
            .setTitle("Verify Password")
            .setMessage("Enter your current password to continue")
            .setView(input)
            .setPositiveButton("Verify") { _, _ ->
                val entered = input.text.toString()
                verifyPasswordWithServer(entered, onVerified)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun verifyPasswordWithServer(
        password: String,
        onSuccess: () -> Unit
    ) {
        lifecycleScope.launch {
            try {
                AuthRepository.login(
                    role = UserSession.role ?: return@launch,
                    email = UserSession.email ?: return@launch,
                    password = password
                )
                onSuccess()
            } catch (e: Exception) {
                Toast.makeText(
                    this@ActivitySettings,
                    "Incorrect password",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
