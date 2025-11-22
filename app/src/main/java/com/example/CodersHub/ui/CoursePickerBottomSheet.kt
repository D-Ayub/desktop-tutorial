package com.example.CodersHub.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.CodersHub.R
import com.example.CodersHub.adapter.CoursePickerAdapter
import com.example.CodersHub.data.AppDatabase
import com.example.CodersHub.data.entities.CourseEntity
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CoursePickerBottomSheet : BottomSheetDialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.bottom_sheet_course_picker, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val recycler = view.findViewById<RecyclerView>(R.id.rvCoursePicker)
        recycler.layoutManager = LinearLayoutManager(requireContext())

        viewLifecycleOwner.lifecycleScope.launch {
            val courses = withContext(Dispatchers.IO) {
                loadCourses()
            }
            recycler.adapter = CoursePickerAdapter(courses) { course ->
                parentFragmentManager.setFragmentResult(
                    REQUEST_KEY,
                    Bundle().apply {
                        putString(ARG_TITLE, course.title)
                        putString(ARG_DESCRIPTION, course.description)
                        putInt(ARG_IMAGE, course.imageResId)
                    }
                )
                dismiss()
            }
        }
    }

    private suspend fun loadCourses(): List<CourseEntity> {
        val db = AppDatabase.getDatabase(requireContext())
        return db.courseDao().getAllCourses()
    }

    companion object {
        const val REQUEST_KEY = "course_picker_result"
        const val ARG_TITLE = "course_title"
        const val ARG_DESCRIPTION = "course_description"
        const val ARG_IMAGE = "course_image"

        fun newInstance(): CoursePickerBottomSheet = CoursePickerBottomSheet()
    }
}


