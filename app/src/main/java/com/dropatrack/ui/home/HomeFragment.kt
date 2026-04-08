package com.dropatrack.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.dropatrack.databinding.FragmentHomeBinding
import com.dropatrack.ui.home.adapter.PublicRoomsAdapter
import com.dropatrack.ui.home.model.PublicRoomUi

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        val root = binding.root

        val adapter = PublicRoomsAdapter(
            onClick = { room ->
                val action = com.dropatrack.R.id.action_homeFragment_to_roomFragment
                findNavController().navigate(action, Bundle().apply { putString("roomSlug", room.slug) })
            }
        )

        binding.recyclerPublicRooms.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerPublicRooms.adapter = adapter

        // Placeholder data until Supabase queries are implemented.
        adapter.submitList(
            listOf(
                PublicRoomUi(name = "Chill Indonesian Hits", slug = "chill-id"),
                PublicRoomUi(name = "EDM Room", slug = "edm-room")
            )
        )

        binding.btnJoinRoom.setOnClickListener {
            val slug = binding.inputSlug.text?.toString().orEmpty().trim()
            if (slug.isNotBlank()) {
                val action = com.dropatrack.R.id.action_homeFragment_to_roomFragment
                findNavController().navigate(action, Bundle().apply { putString("roomSlug", slug) })
            } else {
                binding.inputSlug.error = "Required"
            }
        }

        binding.btnCreateRoom.setOnClickListener {
            // For now, reuse join navigation; actual create will insert room row + then navigate.
            val slug = binding.inputSlug.text?.toString().orEmpty().trim()
            if (slug.isNotBlank()) {
                val action = com.dropatrack.R.id.action_homeFragment_to_roomFragment
                findNavController().navigate(action, Bundle().apply { putString("roomSlug", slug) })
            } else {
                binding.inputSlug.error = "Required"
            }
        }

        return root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}