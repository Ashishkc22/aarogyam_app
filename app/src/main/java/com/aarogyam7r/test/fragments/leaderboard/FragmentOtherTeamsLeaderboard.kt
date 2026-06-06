package com.aarogyam7r.test.fragments.leaderboard

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.aarogyam7r.test.R
import com.aarogyam7r.test.activities.Home
import com.aarogyam7r.test.adapters.leaderboard.LeaderboardListAdapter
import com.aarogyam7r.test.adapters.leaderboard.OtherTeamsLeaderboardListAdapter
import com.aarogyam7r.test.databinding.FragmentOtherTeamsLeaderboardBinding
import com.aarogyam7r.test.repository.ApiResponse
import com.aarogyam7r.test.repository.LeaderboardRepository
import com.aarogyam7r.test.utils.Constants
import com.aarogyam7r.test.utils.getColorFromId
import com.aarogyam7r.test.viewmodels.LeaderboardViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class FragmentOtherTeamsLeaderboard : Fragment() {

    private lateinit var binding: FragmentOtherTeamsLeaderboardBinding
    private var currentPeriod = LeaderboardRepository.Period.TODAY
    private val leaderboardViewModel: LeaderboardViewModel by viewModels()
    private lateinit var leaderboardListAdapter: OtherTeamsLeaderboardListAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentOtherTeamsLeaderboardBinding.inflate(layoutInflater, container, false)

        if (isAdded) {
            setObservers()
            setAdapter()
            getData(currentPeriod)

            binding.btnToday.setOnClickListener {
                btnToday()
                binding.btnClaim.isEnabled = false
                getData(LeaderboardRepository.Period.TODAY)
            }

            binding.btnWeek.setOnClickListener {
                btnWeek()
                binding.btnClaim.isEnabled = false
                getData(LeaderboardRepository.Period.WEEK)
            }

            binding.btnMonth.setOnClickListener {
                btnMonth()
                binding.btnClaim.isEnabled = false
                getData(LeaderboardRepository.Period.MONTH)
            }

            binding.btnAllTime.setOnClickListener {
                btnAllTime()
                binding.btnClaim.isEnabled = false
                getData(LeaderboardRepository.Period.ALL_TIME)
            }

            binding.pullToRefresh.setOnRefreshListener { refreshData() }

            binding.updateProfileBtn.setOnClickListener {
                (activity as Home).openUpdateProfile()
            }

            binding.btnClaim.setOnClickListener {
                val feID = (activity as Home).feId
                val feName = (activity as Home).feName
                val contactUs = (activity as Home).contactUs
                Toast.makeText(activity, contactUs, Toast.LENGTH_SHORT).show()
                val intentWhatsapp = Intent(Intent.ACTION_VIEW)
                val url: String = when (currentPeriod) {
                    LeaderboardRepository.Period.TODAY -> {
                        "https://wa.me/+91$contactUs?text=Hii%20I%20$feName($feID)%20Won%20Reward%20Today"
                    }

                    LeaderboardRepository.Period.WEEK -> {
                        "https://wa.me/+91$contactUs?text=Hii%20I%20$feName($feID)%20Won%20Reward%20This%20Week"
                    }

                    LeaderboardRepository.Period.MONTH -> {
                        "https://wa.me/+91$contactUs?text=Hii%20I%20$feName($feID)%20Won%20Reward%20This%20Month"
                    }

                    LeaderboardRepository.Period.ALL_TIME -> {
                        "https://wa.me/+91$contactUs?text=Hii%20I%20$feName($feID)%20Won%20Reward%20All%20Time"
                    }
                }

                intentWhatsapp.setData(Uri.parse(url))
                intentWhatsapp.setPackage("com.whatsapp")
                startActivity(intentWhatsapp)
            }
        }

        return binding.root
    }

    private fun refreshData() {
        getData(currentPeriod)
        binding.pullToRefresh.isRefreshing = false
    }

    private fun getData(period: LeaderboardRepository.Period) {
        if (isAdded) {
            this.currentPeriod = period
            leaderboardViewModel.getOtherTeamsLeaderboard(currentPeriod)
        }
    }

    private fun btnToday() {
        binding.btnToday.setTextColor(resources.getColorFromId(R.color.purple_500))
        binding.btnWeek.setTextColor(resources.getColorFromId(R.color.black))
        binding.btnMonth.setTextColor(resources.getColorFromId(R.color.black))
        binding.btnAllTime.setTextColor(resources.getColorFromId(R.color.black))
    }

    private fun btnWeek() {
        binding.btnToday.setTextColor(resources.getColorFromId(R.color.black))
        binding.btnWeek.setTextColor(resources.getColorFromId(R.color.purple_500))
        binding.btnMonth.setTextColor(resources.getColorFromId(R.color.black))
        binding.btnAllTime.setTextColor(resources.getColorFromId(R.color.black))
    }

    private fun btnMonth() {
        binding.btnToday.setTextColor(resources.getColorFromId(R.color.black))
        binding.btnWeek.setTextColor(resources.getColorFromId(R.color.black))
        binding.btnMonth.setTextColor(resources.getColorFromId(R.color.purple_500))
        binding.btnAllTime.setTextColor(resources.getColorFromId(R.color.black))
    }

    private fun btnAllTime() {
        binding.btnToday.setTextColor(resources.getColorFromId(R.color.black))
        binding.btnWeek.setTextColor(resources.getColorFromId(R.color.black))
        binding.btnMonth.setTextColor(resources.getColorFromId(R.color.black))
        binding.btnAllTime.setTextColor(resources.getColorFromId(R.color.purple_500))
    }

    private fun setObservers() {
        leaderboardViewModel.teamsLeaderboardData.observe(viewLifecycleOwner) { response ->
            when(response) {
                is ApiResponse.Error -> {
                    errorVisible(response.errorMessage)
                }
                is ApiResponse.Loading -> {
                    progressVisible()
                }
                is ApiResponse.Success -> {
                    response.data?.let { data ->
                        if (data.status == Constants.STATUS_SUCCESS) {
                            if (data.data.isEmpty()) {
                                mainLayoutVisible()
                                noDataVisible()
                            } else {
                                leaderboardListAdapter.setData(data.data)
                                mainLayoutVisible()
                                recyclerVisible()
                            }
                        } else {
                            errorVisible(data.status.toString())
                        }
                    }
                }
            }
        }
    }

    private fun setAdapter() {
        context?.let { context ->
            leaderboardListAdapter = OtherTeamsLeaderboardListAdapter(context)

            binding.rvLeader.apply {
                layoutManager = LinearLayoutManager(context)
                adapter = leaderboardListAdapter
            }
        }
    }

    private fun progressVisible() {
        binding.progressBar.visibility = View.VISIBLE
        binding.mainLayout.visibility = View.GONE
        binding.errorLayout.visibility = View.GONE
    }

    private fun mainLayoutVisible() {
        binding.progressBar.visibility = View.GONE
        binding.mainLayout.visibility = View.VISIBLE
        binding.errorLayout.visibility = View.GONE
    }

    private fun errorVisible(s: String) {
        binding.progressBar.visibility = View.GONE
        binding.mainLayout.visibility = View.GONE
        binding.errorLayout.visibility = View.VISIBLE
        binding.errorTxtView.text = s
        binding.errorTxtView.visibility = View.VISIBLE
        binding.updateProfileBtn.visibility = View.GONE
        binding.pendingScreen.visibility = View.GONE
    }

    private fun updateProfileVisible() {
        binding.progressBar.visibility = View.GONE
        binding.mainLayout.visibility = View.GONE
        binding.errorLayout.visibility = View.VISIBLE
        binding.errorTxtView.visibility = View.GONE
        binding.updateProfileBtn.visibility = View.VISIBLE
        binding.pendingScreen.visibility = View.GONE
    }

    private fun pendingScreenVisible() {
        binding.progressBar.visibility = View.GONE
        binding.mainLayout.visibility = View.GONE
        binding.errorLayout.visibility = View.VISIBLE
        binding.errorTxtView.visibility = View.GONE
        binding.updateProfileBtn.visibility = View.GONE
        binding.pendingScreen.visibility = View.VISIBLE
    }

    private fun noDataVisible() {
        binding.recyclerLayout.visibility = View.GONE
        binding.noDataLayout.visibility = View.VISIBLE
    }

    private fun recyclerVisible() {
        binding.recyclerLayout.visibility = View.VISIBLE
        binding.noDataLayout.visibility = View.GONE
    }
}