package com.example.CodersHub

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.CodersHub.data.ProfilePreferences
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import java.util.Locale

class ProfileSettingsActivity : AppCompatActivity() {

    private lateinit var nameInput: TextInputEditText
    private lateinit var bioInput: TextInputEditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile_settings)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarProfileSettings)
        toolbar.setNavigationOnClickListener { finish() }

        nameInput = findViewById(R.id.etProfileName)
        bioInput = findViewById(R.id.etProfileBio)
        val saveButton = findViewById<Button>(R.id.btnSaveProfile)

        val currentUser = FirebaseAuth.getInstance().currentUser
        val defaultName = ProfilePreferences.getName(this)
            ?: currentUser?.displayName
            ?: currentUser?.email
                ?.substringBefore('@')
                ?.replaceFirstChar { ch ->
                    if (ch.isLowerCase()) {
                        ch.titlecase(Locale.getDefault())
                    } else {
                        ch.toString()
                    }
                }
            ?: getString(R.string.profile_default_name)
        val defaultBio = ProfilePreferences.getBio(this) ?: getString(R.string.profile_default_bio)

        nameInput.setText(defaultName)
        bioInput.setText(defaultBio)

        saveButton.setOnClickListener {
            val name = nameInput.text?.toString()?.trim().orEmpty()
            val bio = bioInput.text?.toString()?.trim().orEmpty()

            ProfilePreferences.saveProfile(
                this,
                name.ifBlank { getString(R.string.profile_default_name) },
                bio.ifBlank { getString(R.string.profile_default_bio) }
            )

            Toast.makeText(this, R.string.profile_saved, Toast.LENGTH_SHORT).show()
            setResult(Activity.RESULT_OK)
            finish()
        }
    }
}

