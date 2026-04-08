package com.dropatrack.ui.room.pager

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.dropatrack.ui.room.tabs.UsersFragment
import com.dropatrack.ui.room.tabs.YoutubeFragment

class RoomPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> YoutubeFragment()
            else -> UsersFragment()
        }
    }
}

