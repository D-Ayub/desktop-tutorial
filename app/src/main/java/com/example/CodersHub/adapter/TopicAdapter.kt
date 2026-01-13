package com.example.CodersHub.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.CodersHub.R
import com.example.CodersHub.data.entities.TopicEntity

class TopicAdapter(
    private val onItemClick: (TopicEntity) -> Unit
) : ListAdapter<TopicEntity, TopicAdapter.TopicViewHolder>(DiffCallback) {

    inner class TopicViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val title: TextView = itemView.findViewById(R.id.tvTopicTitle)

        fun bind(topic: TopicEntity) {
            title.text = topic.title
            itemView.setOnClickListener { onItemClick(topic) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TopicViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_topic_button, parent, false)
        return TopicViewHolder(view)
    }

    override fun onBindViewHolder(holder: TopicViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object DiffCallback : DiffUtil.ItemCallback<TopicEntity>() {
        override fun areItemsTheSame(oldItem: TopicEntity, newItem: TopicEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: TopicEntity, newItem: TopicEntity): Boolean {
            return oldItem == newItem
        }
    }
}