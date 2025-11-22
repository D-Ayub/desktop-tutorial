package com.example.CodersHub.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.CodersHub.R
import com.example.CodersHub.data.entities.CourseEntity

class CoursePickerAdapter(
    private val courses: List<CourseEntity>,
    private val onCourseClick: (CourseEntity) -> Unit
) : RecyclerView.Adapter<CoursePickerAdapter.PickerViewHolder>() {

    inner class PickerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val title: TextView = itemView.findViewById(R.id.tvPickerTitle)
        private val description: TextView = itemView.findViewById(R.id.tvPickerDescription)
        private val image: ImageView = itemView.findViewById(R.id.ivPickerImage)

        fun bind(course: CourseEntity) {
            title.text = course.title
            description.text = course.description
            image.setImageResource(course.imageResId)
            itemView.setOnClickListener { onCourseClick(course) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PickerViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_course_picker, parent, false)
        return PickerViewHolder(view)
    }

    override fun onBindViewHolder(holder: PickerViewHolder, position: Int) {
        holder.bind(courses[position])
    }

    override fun getItemCount(): Int = courses.size
}


