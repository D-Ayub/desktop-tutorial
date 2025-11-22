package com.example.CodersHub.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import com.example.CodersHub.R
import com.example.CodersHub.data.entities.TopicEntity
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class TopicDetailsBottomSheet : BottomSheetDialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.bottom_sheet_topic_details, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val title = view.findViewById<TextView>(R.id.tvTopicDetailTitle)
        val description = view.findViewById<TextView>(R.id.tvTopicDetailDescription)
        val button = view.findViewById<Button>(R.id.btnTopicContinue)

        title.text = arguments?.getString(ARG_TITLE)
        description.text = arguments?.getString(ARG_DESCRIPTION)

        button.setOnClickListener { dismiss() }
    }

    companion object {
        private const val ARG_TITLE = "topic_title"
        private const val ARG_DESCRIPTION = "topic_description"

        fun newInstance(topic: TopicEntity): TopicDetailsBottomSheet {
            val sheet = TopicDetailsBottomSheet()
            sheet.arguments = Bundle().apply {
                putString(ARG_TITLE, topic.title)
                putString(ARG_DESCRIPTION, topic.description)
            }
            return sheet
        }
    }
}