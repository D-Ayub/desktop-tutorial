package com.example.CodersHub.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.CodersHub.R
import com.example.CodersHub.data.CourseTopic

class TopicAdapter(
    private var topics: List<CourseTopic>,
    private val onTopicClick: (CourseTopic) -> Unit
) : RecyclerView.Adapter<TopicAdapter.TopicViewHolder>() {

    inner class TopicViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val title: TextView = itemView.findViewById(R.id.tvTopicTitle)

        fun bind(topic: CourseTopic) {
            title.text = topic.title
            itemView.setOnClickListener { onTopicClick(topic) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TopicViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_topic_button, parent, false)
        return TopicViewHolder(view)
    }

    override fun onBindViewHolder(holder: TopicViewHolder, position: Int) {
        holder.bind(topics[position])
    }

    override fun getItemCount(): Int = topics.size

    fun submitList(newTopics: List<CourseTopic>) {
        topics = newTopics
        notifyDataSetChanged()
    }
}


