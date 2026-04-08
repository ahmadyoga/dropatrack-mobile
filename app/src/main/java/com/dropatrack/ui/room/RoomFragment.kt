package com.dropatrack.ui.room

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.dropatrack.R
import com.dropatrack.databinding.FragmentRoomBinding
import com.dropatrack.ui.room.adapter.QueueAdapter
import com.dropatrack.ui.room.model.QueueItemUi
import com.dropatrack.ui.room.pager.RoomPagerAdapter
import com.google.android.material.tabs.TabLayoutMediator

class RoomFragment : Fragment() {

    private var _binding: FragmentRoomBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentRoomBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val slug = arguments?.getString("roomSlug").orEmpty()
        requireActivity().title = if (slug.isBlank()) getString(R.string.title_room) else slug

        binding.toggleMode.check(binding.btnRemote.id)

        val queueAdapter = QueueAdapter()
        binding.recyclerQueue.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerQueue.adapter = queueAdapter

        // Placeholder items until Supabase queue subscription is wired.
        queueAdapter.submitList(
            listOf(
                QueueItemUi(title = "Track 1", subtitle = "youtube_id_1"),
                QueueItemUi(title = "Track 2", subtitle = "youtube_id_2"),
            )
        )

        val pagerAdapter = RoomPagerAdapter(this)
        binding.viewPager.adapter = pagerAdapter

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> getString(R.string.tab_youtube)
                else -> getString(R.string.tab_users)
            }
        }.attach()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

