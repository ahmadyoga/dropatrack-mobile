package com.dropatrack.ui.home.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.dropatrack.databinding.ItemPublicRoomBinding
import com.dropatrack.ui.home.model.PublicRoomUi

class PublicRoomsAdapter(
    private val onClick: (PublicRoomUi) -> Unit,
) : ListAdapter<PublicRoomUi, PublicRoomsAdapter.VH>(Diff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemPublicRoomBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding, onClick)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position))
    }

    class VH(
        private val binding: ItemPublicRoomBinding,
        private val onClick: (PublicRoomUi) -> Unit,
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: PublicRoomUi) {
            binding.tvRoomName.text = item.name
            binding.tvRoomSlug.text = item.slug
            binding.root.setOnClickListener { onClick(item) }
        }
    }

    private object Diff : DiffUtil.ItemCallback<PublicRoomUi>() {
        override fun areItemsTheSame(oldItem: PublicRoomUi, newItem: PublicRoomUi): Boolean = oldItem.slug == newItem.slug
        override fun areContentsTheSame(oldItem: PublicRoomUi, newItem: PublicRoomUi): Boolean = oldItem == newItem
    }
}

