package com.dropatrack.ui.room.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.dropatrack.databinding.ItemQueueBinding
import com.dropatrack.ui.room.model.QueueItemUi

class QueueAdapter : ListAdapter<QueueItemUi, QueueAdapter.VH>(Diff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemQueueBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position))
    }

    class VH(private val binding: ItemQueueBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: QueueItemUi) {
            binding.tvTitle.text = item.title
            binding.tvSubtitle.text = item.subtitle
        }
    }

    private object Diff : DiffUtil.ItemCallback<QueueItemUi>() {
        override fun areItemsTheSame(oldItem: QueueItemUi, newItem: QueueItemUi): Boolean =
            oldItem.subtitle == newItem.subtitle

        override fun areContentsTheSame(oldItem: QueueItemUi, newItem: QueueItemUi): Boolean =
            oldItem == newItem
    }
}

