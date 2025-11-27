package com.example.CodersHub.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.example.CodersHub.R
import com.example.CodersHub.data.entities.CourseEntity
import com.example.CodersHub.ui.CourseDetailsBottomSheet

class CourseHorizontalAdapter(
    private val courses: List<CourseEntity>,
    private val activity: AppCompatActivity
) : RecyclerView.Adapter<CourseHorizontalAdapter.CourseViewHolder>() {

    inner class CourseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val img: ImageView = itemView.findViewById(R.id.ivCourseImage)
        val title: TextView = itemView.findViewById(R.id.tvCourseTitle)
        val short: TextView = itemView.findViewById(R.id.tvCourseDescription)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CourseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_course_horizontal, parent, false)
        return CourseViewHolder(view)
    }

    override fun onBindViewHolder(holder: CourseViewHolder, position: Int) {
        val item = courses[position]

        holder.title.text = item.title
        holder.short.text = item.description
        holder.img.setImageResource(item.imageResId)

        holder.itemView.setOnClickListener {
            val sheet = CourseDetailsBottomSheet.newInstance(item)
            sheet.show(activity.supportFragmentManager, "course_details")
        }
    }

    override fun getItemCount(): Int = courses.size
}