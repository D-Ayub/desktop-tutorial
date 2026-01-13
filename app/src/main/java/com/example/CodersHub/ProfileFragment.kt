package com.example.CodersHub

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.example.CodersHub.data.ProfileInsights
import com.example.CodersHub.data.ProfileInsightsProvider
import com.example.CodersHub.data.ProfilePreferences
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import java.util.Locale

class ProfileFragment : Fragment() {

    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    private lateinit var tvName: TextView
    private lateinit var tvSubtitle: TextView
    private lateinit var tvEmail: TextView
    private lateinit var tvAbout: TextView
    private lateinit var tvLearningGoal: TextView
    private lateinit var tvStatCourses: TextView
    private lateinit var tvStatHours: TextView
    private lateinit var tvStatStreak: TextView
    private lateinit var chipSkills: ChipGroup
    private lateinit var ivProfile: ImageView

    private lateinit var insights: ProfileInsights
    private val skillTags = listOf("Android", "Kotlin", "UI/UX", "Firebase", "Git")

    private val settingsLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            updateProfileInfo()
        }
    }

    private val photoPickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            persistUriPermission(uri)
            ProfilePreferences.saveAvatarUri(requireContext(), uri)
            loadAvatar(uri)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_profile, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvName = view.findViewById(R.id.tvName)
        tvSubtitle = view.findViewById(R.id.tvSubtitle)
        tvEmail = view.findViewById(R.id.tvEmail)
        tvAbout = view.findViewById(R.id.tvAbout)
        tvLearningGoal = view.findViewById(R.id.tvLearningGoal)
        tvStatCourses = view.findViewById(R.id.tvStatCourses)
        tvStatHours = view.findViewById(R.id.tvStatHours)
        tvStatStreak = view.findViewById(R.id.tvStatStreak)
        chipSkills = view.findViewById(R.id.chipSkills)
        ivProfile = view.findViewById(R.id.ivProfile)

        refreshInsights()
        populateSkillChips()

        val btnBack = view.findViewById<ImageView>(R.id.btnBack)
        val btnChangePhoto = view.findViewById<ImageView>(R.id.btnChangePhoto)
        val cardPro = view.findViewById<LinearLayout>(R.id.cardPro)
        val cardSettings = view.findViewById<LinearLayout>(R.id.cardAccountSettings)
        val cardHelp = view.findViewById<LinearLayout>(R.id.cardHelp)
        val layoutLogout = view.findViewById<LinearLayout>(R.id.layoutLogout)

        btnBack.setOnClickListener { navigateHome() }
        btnChangePhoto.setOnClickListener { openPhotoPicker() }
        ivProfile.setOnClickListener { openPhotoPicker() }
        cardPro.setOnClickListener {
            startActivity(Intent(requireContext(), ProSubscriptionActivity::class.java))
        }
        cardSettings.setOnClickListener {
            settingsLauncher.launch(Intent(requireContext(), ProfileSettingsActivity::class.java))
        }
        cardHelp.setOnClickListener {
            (activity as? MainActivity)?.selectSupportTab()
        }
        layoutLogout.setOnClickListener { confirmLogout() }

        updateProfileInfo()
    }

    override fun onResume() {
        super.onResume()
        refreshInsights()
        updateProfileInfo()
    }

    private fun openPhotoPicker() {
        photoPickerLauncher.launch("image/*")
    }

    private fun persistUriPermission(uri: Uri) {
        try {
            requireContext().contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: SecurityException) {
            // ignore if provider doesn't support persistable permissions
        }
    }

    private fun updateProfileInfo() {
        if (!isAdded) return
        val context = requireContext()
        val user = auth.currentUser

        val name = ProfilePreferences.getName(context)
            ?: user?.displayName
            ?: user?.email
                ?.substringBefore('@')
                ?.replaceFirstChar { ch ->
                    if (ch.isLowerCase()) {
                        ch.titlecase(Locale.getDefault())
                    } else {
                        ch.toString()
                    }
                }
            ?: getString(R.string.profile_default_name)

        val bio = ProfilePreferences.getBio(context) ?: getString(R.string.profile_default_bio)
        val email = user?.email ?: getString(R.string.profile_guest_email)

        tvName.text = name
        tvSubtitle.text = bio
        tvEmail.text = email
        tvAbout.text = bio
        tvLearningGoal.text = getString(R.string.profile_goal_template, name, insights.weeklyGoalHours)

        val avatarUri = ProfilePreferences.getAvatarUri(context)
        when {
            avatarUri != null -> loadAvatar(avatarUri)
            user?.photoUrl != null -> loadAvatar(user.photoUrl!!)
            else -> ivProfile.setImageResource(R.drawable.ic_profile_avatar)
        }
    }

    private fun loadAvatar(uri: Uri) {
        if (!isAdded) return
        Glide.with(this)
            .load(uri)
            .placeholder(R.drawable.ic_profile_avatar)
            .error(R.drawable.ic_profile_avatar)
            .into(ivProfile)
    }

    private fun navigateHome() {
        val main = activity as? MainActivity
        if (main != null) {
            main.selectHomeTab()
        } else {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun confirmLogout() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.profile_logout_title)
            .setMessage(R.string.profile_logout_message)
            .setNegativeButton(R.string.profile_logout_negative, null)
            .setPositiveButton(R.string.profile_logout_positive) { _, _ ->
                performLogout()
            }
            .show()
    }

    private fun performLogout() {
        ProfilePreferences.clear(requireContext())
        auth.signOut()
        val intent = Intent(requireContext(), LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
    }

    private fun bindStats() {
        tvStatCourses.text = insights.completedCourses.toString()
        tvStatHours.text = insights.learningHours.toString()
        tvStatStreak.text = insights.studyStreakDays.toString()
    }

    private fun refreshInsights() {
        if (!isAdded) return
        insights = ProfileInsightsProvider.getInsights(requireContext())
        bindStats()
    }

    private fun populateSkillChips() {
        chipSkills.removeAllViews()
        skillTags.forEach { skill ->
            val chip = Chip(requireContext()).apply {
                text = skill
                isCheckable = false
                isClickable = false
            }
            chipSkills.addView(chip)
        }
    }
}