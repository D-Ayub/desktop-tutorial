package com.example.CodersHub

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.CodersHub.adapter.TopicAdapter
import com.example.CodersHub.data.CourseTopic
import com.example.CodersHub.data.CourseTopics
import com.example.CodersHub.data.UserPreferences
import com.example.CodersHub.ui.CoursePickerBottomSheet

class LearnFragment : Fragment() {

    private lateinit var welcomeState: View
    private lateinit var topicsState: View
    private lateinit var selectedCourseTitle: TextView
    private lateinit var selectedCourseImage: ImageView
    private lateinit var topicsRecycler: RecyclerView
    private lateinit var topicAdapter: TopicAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_learn, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        welcomeState = view.findViewById(R.id.layoutWelcomeState)
        topicsState = view.findViewById(R.id.layoutTopicsState)
        selectedCourseTitle = view.findViewById(R.id.tvSelectedCourseTitle)
        selectedCourseImage = view.findViewById(R.id.ivSelectedCourse)
        val cardCoursePicker = view.findViewById<View>(R.id.cardCoursePicker)
        topicsRecycler = view.findViewById(R.id.rvTopics)

        topicAdapter = TopicAdapter(emptyList()) { topic ->
            showTopicDetails(topic)
        }
        topicsRecycler.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = topicAdapter
        }

        cardCoursePicker.setOnClickListener {
            CoursePickerBottomSheet.newInstance()
                .show(parentFragmentManager, "course_picker")
        }

        parentFragmentManager.setFragmentResultListener(
            CoursePickerBottomSheet.REQUEST_KEY,
            viewLifecycleOwner
        ) { _, bundle ->
            val title = bundle.getString(CoursePickerBottomSheet.ARG_TITLE) ?: return@setFragmentResultListener
            val imageRes = bundle.getInt(CoursePickerBottomSheet.ARG_IMAGE, 0)
            UserPreferences.setSelectedCourse(requireContext(), title, imageRes)
            updateState()
        }

        updateState()
    }

    private fun updateState() {
        val hasSelectedCourse = UserPreferences.hasSelectedCourse(requireContext())
        welcomeState.isVisible = !hasSelectedCourse
        topicsState.isVisible = hasSelectedCourse

        if (hasSelectedCourse) {
            val title = UserPreferences.getSelectedCourseTitle(requireContext()) ?: getString(R.string.app_name)
            val imageRes = UserPreferences.getSelectedCourseImageRes(requireContext()).takeIf { it != 0 }
                ?: R.drawable.sample_course_image

            selectedCourseTitle.text = title
            selectedCourseImage.setImageResource(imageRes)

            val topics = CourseTopics.getTopics(title)
            topicAdapter.submitList(topics)
        } else {
            topicAdapter.submitList(emptyList())
        }
    }

    private fun showTopicDetails(topic: CourseTopic) {
        val courseTitle = UserPreferences.getSelectedCourseTitle(requireContext()) ?: ""
        val topics = CourseTopics.getTopics(courseTitle)
        val topicIndex = topics.indexOfFirst { it.id == topic.id }
        
        if (topicIndex >= 0) {
            val intent = TopicDetailsActivity.createIntent(requireContext(), topic, courseTitle, topicIndex)
            startActivity(intent)
        }
    }
}