package com.aarogyam7r.test.fragments.leaderboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.viewpager.widget.ViewPager.OnPageChangeListener
import com.aarogyam7r.test.R
import com.aarogyam7r.test.adapters.ViewPagerAdapter
import com.aarogyam7r.test.databinding.FragmentLeaderboardBinding
import com.aarogyam7r.test.helpers.UserDetails

class FragmentLeaderboard : Fragment() {

    private lateinit var binding: FragmentLeaderboardBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentLeaderboardBinding.inflate(inflater, container, false)

        val isUserTL = UserDetails.isUserTL()

        binding.toggleGroup.addOnButtonCheckedListener { group, checkedId, isChecked ->
            if (isChecked) {
                if (checkedId == R.id.btnMyTeam) {
                    binding.viewPager.currentItem = 1
                } else {
                    binding.viewPager.currentItem = 0
                }
            }
        }

        val pagerAdapter = ViewPagerAdapter(childFragmentManager)

        if (isUserTL) {
            pagerAdapter.add(FragmentOtherTeamsLeaderboard(), "OtherTeamsLeaderboard")
        } else {
            binding.toggleGroup.visibility = View.GONE
        }

        pagerAdapter.add(FragmentMyTeamLeaderboard(), "MyTeamLeaderboard")

        binding.viewPager.adapter = pagerAdapter
        if (isUserTL) {
            binding.viewPager.setCurrentItem(1, false)
        }

        binding.viewPager.addOnPageChangeListener(object : OnPageChangeListener {
            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int,
            ) {

            }

            override fun onPageSelected(position: Int) {
                if (position == 1) {
                    binding.toggleGroup.check(R.id.btnMyTeam)
                } else {
                    binding.toggleGroup.check(R.id.btnOtherTeams)
                }
            }

            override fun onPageScrollStateChanged(state: Int) {

            }

        })

        return binding.root
    }

    fun refreshData() {
        // TODO: Implement 
    }

    companion object {
        @JvmStatic
        fun newInstance() =
            FragmentLeaderboard()
    }
}