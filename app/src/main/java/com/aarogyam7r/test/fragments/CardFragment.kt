package com.aarogyam7r.test.fragments

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.OnScrollListener
import com.aarogyam7r.test.R
import com.aarogyam7r.test.SavedData.CardFabClickData
import com.aarogyam7r.test.activities.AddCard
import com.aarogyam7r.test.activities.Home
import com.aarogyam7r.test.activities.LocationSet
import com.aarogyam7r.test.activities.PhotoSelect
import com.aarogyam7r.test.activities.ScannedBarcodeActivity
import com.aarogyam7r.test.activities.ScannedBarcodeActivity.Companion.getIntent
import com.aarogyam7r.test.activities.location.LocationSetActivity
import com.aarogyam7r.test.adapters.cards.PagingCardsListAdapter
import com.aarogyam7r.test.databinding.FragmentCardBinding
import com.aarogyam7r.test.helpers.Common
import com.aarogyam7r.test.interfaces.CardsAdapterListener
import com.aarogyam7r.test.models.cards.Card
import com.aarogyam7r.test.models.cards.CardsCount
import com.aarogyam7r.test.paging.PagingLoaderAdapter
import com.aarogyam7r.test.recyclerview.StickyHeaderItemDecorator
import com.aarogyam7r.test.repository.ApiResponse
import com.aarogyam7r.test.utils.Constants
import com.aarogyam7r.test.utils.PrintHelper
import com.aarogyam7r.test.utils.RedirectionHelper
import com.aarogyam7r.test.utils.editDiscardedCard
import com.aarogyam7r.test.utils.editIncompleteCard
import com.aarogyam7r.test.utils.enums.CardsDataType
import com.aarogyam7r.test.utils.getColorFromId
import com.aarogyam7r.test.utils.showToast
import com.aarogyam7r.test.viewmodels.CardsViewModel
import com.shashank.sony.fancytoastlib.FancyToast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class CardFragment : Fragment() {

    companion object {
        private var IMAGE_PICK_CODE: Int = 4858458
    }

    private lateinit var binding: FragmentCardBinding
    private var cardFabClickData: CardFabClickData? = null

    private val cardsViewModel: CardsViewModel by viewModels()
    private lateinit var cardsListAdapter: PagingCardsListAdapter
    private var currentCardsDataType = CardsDataType.SUBMITTED
    private lateinit var bottomBarHideAnim: Animation
    private lateinit var bottomBarShowAnim: Animation
    private lateinit var stickyHeaderItemDecorator: StickyHeaderItemDecorator

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putSerializable("currentCardsDataType", currentCardsDataType)
        super.onSaveInstanceState(outState)
    }

    override fun onResume() {
        super.onResume()
        if (RedirectionHelper.printReceipt) {
            RedirectionHelper.printReceipt = false
            RedirectionHelper.cardToPrint?.let { card ->
                context?.let { PrintHelper.printReceipt(it, card) }
            }
        }

        if (RedirectionHelper.refreshCards) {
            if (currentCardsDataType == RedirectionHelper.currentCardsDataType) {
                refreshCardsData()
            } else {
                getCardsData(RedirectionHelper.currentCardsDataType)
            }
            getCardsCount()
            RedirectionHelper.refreshCards = false
        }

        if (RedirectionHelper.refreshLeaderboardData) {
            if (activity != null) {
                (activity as? Home)?.apply {
                    if (leaderBoardFragment != null) {
                        leaderBoardFragment.refreshData()
                    }
                }
            }
            RedirectionHelper.refreshLeaderboardData = false
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentCardBinding.inflate(layoutInflater, container, false)

        if (isAdded) {
            setAdapter()
            setObservers()
            initAnims()
            init(savedInstanceState)

            binding.scanQrBtn.setOnClickListener {
                if (currentCardsDataType == CardsDataType.RECEIVED) {
                    context?.let {
                        startActivity(
                            getIntent(
                                it,
                                ScannedBarcodeActivity.ScannerType.RECEIVED_STATUS
                            )
                        )
                    }
                } else {
                    Common.searchCards(
                        activity, "qr"
                    )
                }
            }

            cardFabClickData = CardFabClickData(activity)

            binding.addCardBtn.setOnClickListener {
                cardsViewModel.getIncompletePreviousCardsCount {
                    if (it > 10) {
                        Toast.makeText(context, "⚠ Submit Incomplete Cards First ⚠", Toast.LENGTH_SHORT)
                            .show()
                        return@getIncompletePreviousCardsCount
                    }

                    if (cardFabClickData!!.isFirstTimeClickToday) {
                        startActivity(Intent(activity, LocationSetActivity::class.java).putExtra(Constants.INTENT_KEY_LAUNCH_PHOTO_PICKER, ""))
                        cardFabClickData!!.saveLastClickedDate()
                    } else {
                        startActivity((Intent(activity, PhotoSelect::class.java)))
                    }
                }

            }

            binding.refreshLayout.setOnRefreshListener {
                refreshCardsData()
                getCardsCount()
                binding.refreshLayout.isRefreshing = false
            }

            binding.scrollToTopBtn.setOnClickListener {
                binding.rvMain.smoothScrollToPosition(0)
            }

            binding.cardsBottomBar.setSelectionListener {
                getCardsData(it)
            }
        }

        return binding.root
    }

    private fun init(savedInstanceState: Bundle?) {
        currentCardsDataType = if (savedInstanceState == null) {
            CardsDataType.SUBMITTED
        } else {
            savedInstanceState.getSerializable("currentCardsDataType") as CardsDataType
        }
        getCardsData(currentCardsDataType)
        getCardsCount()
    }

    fun refreshCardsData() {
        if (this::cardsListAdapter.isInitialized) {
            cardsListAdapter.refresh()
        }
    }

    private fun getCardsData(dataType: CardsDataType) {
        stickyHeaderItemDecorator.clearHeaderViews()
        currentCardsDataType = dataType
        RedirectionHelper.currentCardsDataType = dataType

        binding.cardsBottomBar.setSelection(dataType)

        cardsListAdapter.submitData(lifecycle, PagingData.empty())
        CoroutineScope(Dispatchers.IO).launch {
            cardsViewModel.getCards(
                dataType
            ).collectLatest {
                cardsListAdapter.submitData(lifecycle, it)
            }
        }
    }

    private fun getCardsCount() {
        cardsViewModel.getCardsCount()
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

            binding.rvMain.addOnScrollListener(object : OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    if (dy > 50) {
                        hideExtraItemsOnScrollDown()
                    } else if (dy < -50) {
                        showExtraItemsOnScrollUp()
                    }

                    val isRecyclerAtTop = !recyclerView.canScrollVertically(-1)
                    if (isRecyclerAtTop) {
                        showExtraItemsOnScrollUp()
                        binding.scrollToTopBtn.hide()
                    } else {
                        binding.scrollToTopBtn.show()
                    }
                }
            })
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == IMAGE_PICK_CODE && resultCode == Activity.RESULT_OK) {
            val uri = data!!.data
            startActivity(Intent(activity, AddCard::class.java).putExtra("path", uri.toString()))
        }
    }

    private fun setObservers() {
        cardsViewModel.cardsCountData.observe(viewLifecycleOwner) {
            when (it) {
                is ApiResponse.Error -> {
                    context?.showToast(it.errorMessage)
                    setCardsCountData(null)
                }

                is ApiResponse.Loading -> {

                }

                is ApiResponse.Success -> {
                    setCardsCountData(it.data)
                }
            }
        }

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
                            refreshCardsData()
                            getCardsCount()
                        } else {
                            context?.showToast(data.message, FancyToast.ERROR)
                        }
                    }
                }
            }
        }
    }

    private fun setCardsCountData(data: CardsCount?) {
        if (data == null) {
            binding.cardsTotalCountTxtView.text = "0"
            binding.cardsDeliveredCountTxtView.text = "0"

            val ratio = 0.0

            binding.cardsRatioTxtView.text = Math.round(ratio).toString() + "%"
            binding.cardsRatioTxtView.setTextColor(resources.getColorFromId(R.color.red))
        } else {
            binding.cardsBottomBar.setCardsCount(data)

            binding.cardsTotalCountTxtView.text = data.total.toString()
            binding.cardsDeliveredCountTxtView.text = data.delivered.toString()
            binding.cardsTotalCountTxtView.alpha = data.textAlpha
            binding.cardsDeliveredCountTxtView.alpha = data.textAlpha

            val submitted = data.total.toDouble()
            val delivered = data.delivered.toDouble()
            val ratio = (delivered / submitted) * 100

            binding.cardsRatioTxtView.text = Math.round(ratio).toString() + "%"
            binding.cardsRatioTxtView.alpha = data.textAlpha

            if (ratio > 80) {
                binding.cardsRatioTxtView.setTextColor(resources.getColorFromId(R.color.green))
            } else if (ratio >= 71 && ratio < 80) {
                binding.cardsRatioTxtView.setTextColor(resources.getColorFromId(R.color.transparent_yellow))
            } else {
                binding.cardsRatioTxtView.setTextColor(resources.getColorFromId(R.color.red))
            }
        }
    }

    private fun initAnims() {
        bottomBarHideAnim = AnimationUtils.loadAnimation(context, R.anim.slide_down)
        bottomBarShowAnim = AnimationUtils.loadAnimation(context, R.anim.slide_up)

        bottomBarHideAnim.setAnimationListener(object : Animation.AnimationListener {
            override fun onAnimationStart(animation: Animation) {}

            override fun onAnimationEnd(animation: Animation) {
                binding.cardsBottomBar.visibility = View.GONE
            }

            override fun onAnimationRepeat(animation: Animation) {}
        })
    }

    private fun hideExtraItemsOnScrollDown() {
        binding.addCardBtn.hide()
        binding.scanQrBtn.hide()

        if (binding.cardsBottomBar.visibility == View.VISIBLE) {
            binding.cardsBottomBar.startAnimation(bottomBarHideAnim)
        }
    }

    private fun showExtraItemsOnScrollUp() {
        binding.addCardBtn.show()
        binding.scanQrBtn.show()

        if (binding.cardsBottomBar.visibility == View.GONE) {
            binding.cardsBottomBar.visibility = View.VISIBLE
            binding.cardsBottomBar.startAnimation(bottomBarShowAnim)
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