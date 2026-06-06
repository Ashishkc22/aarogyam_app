package com.aarogyam7r.test.fragments.tl_mode

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateInterpolator
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.MutableLiveData
import com.aarogyam7r.test.R
import com.aarogyam7r.test.adapters.cards.BaseCardsListAdapter
import com.aarogyam7r.test.databinding.FragmentPendingCardsBinding
import com.aarogyam7r.test.dialogs.DlgDiscardOptions
import com.aarogyam7r.test.helpers.Common
import com.aarogyam7r.test.interfaces.CardsAdapterListener
import com.aarogyam7r.test.models.cards.Card
import com.aarogyam7r.test.repository.ApiResponse
import com.aarogyam7r.test.utils.Constants
import com.aarogyam7r.test.utils.Logger
import com.aarogyam7r.test.utils.RedirectionHelper
import com.aarogyam7r.test.utils.editSubmittedCard
import com.aarogyam7r.test.utils.showToast
import com.aarogyam7r.test.viewmodels.CardsViewModel
import com.aarogyam7r.test.viewmodels.TLModeViewModel
import com.shashank.sony.fancytoastlib.FancyToast
import com.yuyakaido.android.cardstackview.CardStackLayoutManager
import com.yuyakaido.android.cardstackview.CardStackListener
import com.yuyakaido.android.cardstackview.Direction
import com.yuyakaido.android.cardstackview.Duration
import com.yuyakaido.android.cardstackview.SwipeAnimationSetting
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class FragmentPendingCards : Fragment() {

    private lateinit var binding: FragmentPendingCardsBinding
    private lateinit var cardsListAdapter: BaseCardsListAdapter
    private val tlModeViewModel: TLModeViewModel by viewModels()
    private val cardsViewModel: CardsViewModel by viewModels()
    private var totalCards = MutableLiveData<Int>()
    private lateinit var cardStackLayoutManager: CardStackLayoutManager
    private var dlgDiscardOptions: DlgDiscardOptions? = null
    private var currentCardPos = 0
    private var lastCardDiscardReason: String? = null

    companion object {
        @JvmStatic
        fun newInstance() =
            FragmentPendingCards()

        const val TAG = "FragmentPendingCards"
    }

    override fun onResume() {
        super.onResume()
        if (RedirectionHelper.refreshCards) {
            getData()
            RedirectionHelper.refreshCards = false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setFragmentResultListener(DlgDiscardOptions.TAG) { _, bundle ->
            lastCardDiscardReason = bundle.getString("reason")
            swipeCardLeft()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentPendingCardsBinding.inflate(layoutInflater, container, false)

        setAdapter()
        setListeners()
        setObservers()
        getData()

        return binding.root
    }

    private fun getData() {
        tlModeViewModel.getPendingCards()
    }

    private fun setListeners() {
        binding.btnApprove.setOnClickListener {
            swipeCardRight()
        }

        binding.btnDiscard.setOnClickListener {
            showDiscardOptionsDialog()
        }

        binding.refreshLayout.setOnRefreshListener {
            getData()
            binding.refreshLayout.isRefreshing = false
        }
    }

    private fun setObservers() {
        tlModeViewModel.pendingCardsData.observe(viewLifecycleOwner) { response ->
            when(response) {
                is ApiResponse.Error -> {
                    rvErrorViewVisible()
                }
                is ApiResponse.Loading -> {
                    rvLoadingVisible()
                }
                is ApiResponse.Success -> {
                    setData(response.data?.data)
                }
            }
        }

        totalCards.observe(viewLifecycleOwner) {
            binding.tvRemainingCards.text = getString(R.string.remaining_template, it.toString())
        }

        cardsViewModel.cardStatusUpdateData.observe(viewLifecycleOwner) { response ->
            when(response) {
                is ApiResponse.Error -> {
                    Common.closeLoading()
                    context?.showToast(response.errorMessage)
                    binding.rvMain.rewind()
                }
                is ApiResponse.Loading -> {
                    Common.showLoading(context)
                }
                is ApiResponse.Success -> {
                    Common.closeLoading()
                    response.data?.let {
                        if (it.status == Constants.STATUS_SUCCESS) {
                            context?.showToast(getString(R.string.success), FancyToast.SUCCESS)
                        } else {
                            context?.showToast(it.message)
                            binding.rvMain.rewind()
                        }
                    }
                }
            }
        }
    }

    private fun setData(dataList: List<Card>?) {
        if (dataList.isNullOrEmpty()) {
            rvNoDataFoundVisible()
            return
        }
        totalCards.value = dataList.size

        cardsListAdapter.setData(dataList)
        rvMainVisible()
    }

    private fun setAdapter() {
        activity?.let {
            cardsListAdapter = BaseCardsListAdapter(
                it,
                layoutRes = R.layout.row_card_detailed_view,
                listener = object : CardsAdapterListener {
                    override fun onEditCard(card: Card) {
                        context?.editSubmittedCard(card, true)
                    }
                }
            )

            val cardStackListener = object : CardStackListener {
                override fun onCardDragging(direction: Direction?, ratio: Float) {
                    if (direction == Direction.Left && !isDiscardOptionsDlgShowing()) {
                        showDiscardOptionsDialog()
                    }
                }

                override fun onCardSwiped(direction: Direction?) {
                    totalCards.value = totalCards.value!! - 1
                    if (isDiscardOptionsDlgShowing()) {
                        binding.rvMain.post {
                            binding.rvMain.rewind()
                        }
                    } else {
                        val cardId = cardsListAdapter.getCardAtPosition(currentCardPos)._id
                        Logger.d("CardID: $cardId")
                        if (direction == Direction.Left) {
                            cardsViewModel.updateCardStatus(cardId, Constants.CARD_STATUS_DISCARDED, discardReason = lastCardDiscardReason)
                        } else if (direction == Direction.Right) {
                            cardsViewModel.updateCardStatus(cardId, Constants.CARD_STATUS_SUBMITTED)
                        }
                    }
                }

                override fun onCardRewound() {
                    totalCards.value = totalCards.value!! + 1
                }

                override fun onCardCanceled() {

                }

                override fun onCardAppeared(view: View?, position: Int) {
                    currentCardPos = position

                    val data = cardsListAdapter.getCardAtPosition(position)
                    val createdByMap = data.created_by as? Map<*, *>
                    createdByMap?.let { details ->
                        binding.tvVlName.text = details["name"].toString()
                    }
                }

                override fun onCardDisappeared(view: View?, position: Int) {

                }

            }

            cardStackLayoutManager = CardStackLayoutManager(it, cardStackListener)
            cardStackLayoutManager.setDirections(Direction.HORIZONTAL)
            cardStackLayoutManager.setCanScrollVertical(false)

            binding.rvMain.apply {
                adapter = cardsListAdapter
                layoutManager = cardStackLayoutManager
            }
        }
    }

    private fun isDiscardOptionsDlgShowing(): Boolean {
        if (dlgDiscardOptions == null) {
            return false
        }

        if (dlgDiscardOptions!!.dialog == null) {
            return false
        }

        return dlgDiscardOptions!!.dialog!!.isShowing
    }

    private fun showDiscardOptionsDialog() {
        dlgDiscardOptions = DlgDiscardOptions.newInstance()
        dlgDiscardOptions!!.show(parentFragmentManager, DlgDiscardOptions.TAG)
    }

    private fun swipeCardLeft() {
        val setting = SwipeAnimationSetting.Builder()
            .setDirection(Direction.Left)
            .setDuration(Duration.Normal.duration)
            .setInterpolator(AccelerateInterpolator())
            .build()
        cardStackLayoutManager.setSwipeAnimationSetting(setting)
        binding.rvMain.swipe()
    }

    private fun swipeCardRight() {
        val setting = SwipeAnimationSetting.Builder()
            .setDirection(Direction.Right)
            .setDuration(Duration.Normal.duration)
            .setInterpolator(AccelerateInterpolator())
            .build()
        cardStackLayoutManager.setSwipeAnimationSetting(setting)
        binding.rvMain.swipe()
    }

    private fun rvMainVisible() {
        binding.mainLayout.visibility = View.VISIBLE
        binding.rvProgressBar.visibility = View.GONE
        binding.rvNoDataFoundView.visibility = View.GONE
        binding.rvErrorView.visibility = View.GONE
    }

    private fun rvLoadingVisible() {
        binding.mainLayout.visibility = View.GONE
        binding.rvProgressBar.visibility = View.VISIBLE
        binding.rvNoDataFoundView.visibility = View.GONE
        binding.rvErrorView.visibility = View.GONE
    }

    private fun rvNoDataFoundVisible() {
        binding.mainLayout.visibility = View.GONE
        binding.rvProgressBar.visibility = View.GONE
        binding.rvNoDataFoundView.visibility = View.VISIBLE
        binding.rvErrorView.visibility = View.GONE
    }

    private fun rvErrorViewVisible() {
        binding.mainLayout.visibility = View.GONE
        binding.rvProgressBar.visibility = View.GONE
        binding.rvNoDataFoundView.visibility = View.GONE
        binding.rvErrorView.visibility = View.VISIBLE
    }
}