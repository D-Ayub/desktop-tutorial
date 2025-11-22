package com.example.CodersHub.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import com.example.CodersHub.MainActivity
import com.example.CodersHub.R
import com.example.CodersHub.data.entities.CourseEntity
import com.example.CodersHub.data.UserPreferences
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class CourseDetailsBottomSheet : BottomSheetDialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottom_sheet_layout, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val img = view.findViewById<ImageView>(R.id.courseImage)
        val title = view.findViewById<TextView>(R.id.courseTitle)
        val description = view.findViewById<TextView>(R.id.courseDescription)
        val startButton = view.findViewById<Button>(R.id.btn_learn_0)

        title.text = arguments?.getString("title")
        description.text = arguments?.getString("description")

        val imageRes = arguments?.getInt("image") ?: 0
        img.setImageResource(imageRes)

        startButton.setOnClickListener {
            val titleText = arguments?.getString("title").orEmpty()
            val imageResId = arguments?.getInt("image") ?: 0
            UserPreferences.setSelectedCourse(requireContext(), titleText, imageResId)
            (activity as? MainActivity)?.selectLearnTab()
            dismiss()
        }
    }

    companion object {
        fun newInstance(course: CourseEntity): CourseDetailsBottomSheet {
            val sheet = CourseDetailsBottomSheet()
            val args = Bundle()
            args.putString("title", course.title)
            args.putString("description", course.description)
            args.putInt("image", course.imageResId)
            sheet.arguments = args
            return sheet
        }
    }
}

