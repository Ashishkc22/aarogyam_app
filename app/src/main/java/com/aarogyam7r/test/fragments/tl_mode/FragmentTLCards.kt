package com.aarogyam7r.test.fragments.tl_mode

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.recyclerview.widget.LinearLayoutManager
import com.aarogyam7r.test.R
import com.aarogyam7r.test.adapters.cards.PagingCardsListAdapter
import com.aarogyam7r.test.databinding.FragmentAllCardsBinding
import com.aarogyam7r.test.helpers.Common
import com.aarogyam7r.test.interfaces.CardsAdapterListener
import com.aarogyam7r.test.models.cards.Card
import com.aarogyam7r.test.paging.PagingLoaderAdapter
import com.aarogyam7r.test.recyclerview.StickyHeaderItemDecorator
import com.aarogyam7r.test.repository.ApiResponse
import com.aarogyam7r.test.utils.Constants
import com.aarogyam7r.test.utils.editDiscardedCard
import com.aarogyam7r.test.utils.editIncompleteCard
import com.aarogyam7r.test.utils.enums.CardsDataType
import com.aarogyam7r.test.utils.showToast
import com.aarogyam7r.test.viewmodels.CardsViewModel
import com.aarogyam7r.test.viewmodels.TLModeViewModel
import com.shashank.sony.fancytoastlib.FancyToast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class FragmentTLCards : Fragment() {

    private lateinit var binding: FragmentAllCardsBinding
    private lateinit var cardsListAdapter: PagingCardsListAdapter
    private lateinit var stickyHeaderItemDecorator: StickyHeaderItemDecorator
    private val tlModeViewModel: TLModeViewModel by viewModels()
    private lateinit var cardsDataType: CardsDataType
    private val cardsViewModel: CardsViewModel by viewModels()

    companion object {
        @JvmStatic
        fun newInstance(cardsDataType: CardsDataType) =
            FragmentTLCards().apply {
                arguments = Bundle().apply {
                    putString("cardsDataType", cardsDataType.name)
                }
            }

        const val TAG = "FragmentAllCards"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            cardsDataType = CardsDataType.valueOf(it.getString("cardsDataType")!!)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentAllCardsBinding.inflate(layoutInflater, container, false)

        setAdapter()
        setObservers()
        getData()

        binding.refreshLayout.setOnRefreshListener {
            cardsListAdapter.refresh()
            binding.refreshLayout.isRefreshing = false
        }

        return binding.root
    }

    private fun getData() {
        stickyHeaderItemDecorator.clearHeaderViews()

        cardsListAdapter.submitData(lifecycle, PagingData.empty())

        CoroutineScope(Dispatchers.IO).launch {
            tlModeViewModel.getCards(
                cardsDataType
            ).collectLatest {
                cardsListAdapter.submitData(lifecycle, it)
            }
        }
    }

    private fun setObservers() {
        lifecycleScope.launch {
            cardsListAdapter.loadStateFlow.collectLatest { state ->

                when (state.refresh) {
                    is LoadState.Loading -> {
                        rvLoadingVisible()
                    }

                    is LoadState.Error -> {
                        rvErrorViewVisible()
                    }

                    is LoadState.NotLoading -> {
                        rvMainVisible()
                    }
                }
            }
        }

        cardsViewModel.cardStatusUpdateData.observe(viewLifecycleOwner) {
            when (it) {
                is ApiResponse.Error -> {
                    Common.closeLoading()
                    context?.showToast(it.errorMessage)
                }

                is ApiResponse.Loading -> {
                    Common.showLoading(context)
                }

                is ApiResponse.Success -> {
                    Common.closeLoading()
                    it.data?.let { data ->
                        if (data.status == Constants.STATUS_SUCCESS) {
                            if (data.data.status == Constants.CARD_STATUS_DELIVERED) {
                                context?.showToast(getString(R.string.card_activated), FancyToast.SUCCESS)
                            } else {
                                context?.showToast(getString(R.string.card_status_updated), FancyToast.SUCCESS)
                            }
                            cardsListAdapter.refresh()
                        } else {
                            context?.showToast(data.message, FancyToast.ERROR)
                        }
                    }
                }
            }
        }
    }

    private fun setAdapter() {
        activity?.let {
            stickyHeaderItemDecorator = StickyHeaderItemDecorator()
            cardsListAdapter = PagingCardsListAdapter(it)

            cardsListAdapter.setCardsListener(object : CardsAdapterListener {
                override fun onEditCard(card: Card) {
                    when (card.status) {
                        Constants.CARD_STATUS_INCOMPLETE -> {
                            context?.editIncompleteCard(card)
                        }
                        Constants.CARD_STATUS_DISCARDED -> {
                            context?.editDiscardedCard(card)
                        }
                    }
                }

                override fun updateCardStatus(card: Card, newStatus: String) {
                    updateCardStatus(card._id, newStatus)
                }

                override fun refreshHeaders() {
                    stickyHeaderItemDecorator.refreshHeader()
                }
            })

            val retryListener = object : PagingLoaderAdapter.OnRetryClickListener {
                override fun onRetryClick() {
                    cardsListAdapter.retry()
                }
            }

            val footerAdapter = PagingLoaderAdapter(retryListener)
            val headerAdapter = PagingLoaderAdapter(retryListener)

            binding.rvMain.apply {
                layoutManager = LinearLayoutManager(context)
                adapter = cardsListAdapter.withLoadStateHeaderAndFooter(
                    header = headerAdapter,
                    footer = footerAdapter
                )

                stickyHeaderItemDecorator.attachRecyclerView(cardsListAdapter, this, cardsListAdapter)
            }
        }
    }

    private fun updateCardStatus(cardId: String, newStatus: String) {
        cardsViewModel.updateCardStatus(cardId, newStatus)
    }

    private fun rvMainVisible() {
        binding.rvMain.visibility = View.VISIBLE
        binding.rvProgressBar.visibility = View.GONE
        binding.rvNoDataFoundView.visibility = View.GONE
        binding.rvErrorView.visibility = View.GONE
    }

    private fun rvLoadingVisible() {
        binding.rvMain.visibility = View.GONE
        binding.rvProgressBar.visibility = View.VISIBLE
        binding.rvNoDataFoundView.visibility = View.GONE
        binding.rvErrorView.visibility = View.GONE
    }

    private fun rvNoDataFoundVisible() {
        binding.rvMain.visibility = View.GONE
        binding.rvProgressBar.visibility = View.GONE
        binding.rvNoDataFoundView.visibility = View.VISIBLE
        binding.rvErrorView.visibility = View.GONE
    }

    private fun rvErrorViewVisible() {
        binding.rvMain.visibility = View.GONE
        binding.rvProgressBar.visibility = View.GONE
        binding.rvNoDataFoundView.visibility = View.GONE
        binding.rvErrorView.visibility = View.VISIBLE
    }
}