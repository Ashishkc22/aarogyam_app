package com.aarogyam7r.test.recyclerview.viewholders

import android.content.Context
import android.graphics.Canvas
import android.view.View
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.aarogyam7r.test.R
import com.aarogyam7r.test.adapters.cards.BaseCardsListAdapter
import com.aarogyam7r.test.databinding.ListCardDateItemBinding
import com.aarogyam7r.test.interfaces.CardsAdapterListener
import com.aarogyam7r.test.models.cards.CardsData
import com.aarogyam7r.test.recyclerview.AdaptiveSpacingItemDecoration
import com.aarogyam7r.test.utils.Constants
import com.aarogyam7r.test.utils.getColorFromId
import com.aarogyam7r.test.utils.getDrawableFromId
import com.aarogyam7r.test.utils.removeAllItemDecorations
import it.xabaras.android.recyclerview.swipedecorator.RecyclerViewSwipeDecorator

class DateHeaderViewHolder(
    private val context: Context,
    itemView: View,
    private val cardsListener: CardsAdapterListener?,
) : RecyclerView.ViewHolder(itemView) {
    private val binding = ListCardDateItemBinding.bind(itemView)

    fun bindData(data: CardsData, setupTouchHelper: Boolean) {
        binding.tvDate.text = String.format("%s (%s)", data.date, data.count)

        if (data.areCardsHidden) {
            hideRv()
        } else {
            showRv()
        }

        binding.headerLayout.setOnClickListener {
            if (!data.areCardsHidden) {
                hideRv()
                data.areCardsHidden = true
            } else {
                showRv()
                data.areCardsHidden = false
            }
        }

        val cardsAdapter = BaseCardsListAdapter(context, data.data, cardsListener)
        binding.rvMain.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = cardsAdapter
        }
        if (setupTouchHelper) setUpTouchHelper(cardsAdapter, binding.rvMain)
    }

    private fun hideRv() {
        binding.rvMain.visibility = View.GONE
        binding.tvHideShow.text = "Show"
        binding.ivHideShow.setImageDrawable(
            context.getDrawableFromId(R.drawable.ic_baseline_keyboard_arrow_down_24)
        )
    }

    private fun showRv() {
        binding.tvHideShow.text = "Hide"
        binding.rvMain.visibility = View.VISIBLE
        binding.ivHideShow.setImageDrawable(
            context.getDrawableFromId(R.drawable.ic_baseline_keyboard_arrow_up_24)
        )
    }

    private fun setUpTouchHelper(
        cardsListAdapter: BaseCardsListAdapter,
        recyclerView: RecyclerView,
    ) {
        val simpleCallback: ItemTouchHelper.SimpleCallback = object :
            ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.RIGHT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder,
            ): Boolean {
                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.bindingAdapterPosition
                val card = cardsListAdapter.getCardAtPosition(position)

                when (direction) {
                    ItemTouchHelper.RIGHT -> {
                        if (card.status.equals(Constants.CARD_STATUS_RECEIVED, ignoreCase = true)) {
                            cardsListener?.updateCardStatus(card, Constants.CARD_STATUS_DELIVERED)
                        } else if (card.status.equals(Constants.CARD_STATUS_PRINTED, true)) {
                            cardsListener?.updateCardStatus(card, Constants.CARD_STATUS_RECEIVED)
                        }
                    }
                }
            }

            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean,
            ) {
                val position = viewHolder.bindingAdapterPosition
                val card = cardsListAdapter.getCardAtPosition(position)
                if (card.status.equals(Constants.CARD_STATUS_PRINTED, ignoreCase = true) ||
                    card.status.equals(Constants.CARD_STATUS_RECEIVED, ignoreCase = true)
                    ) {
                    RecyclerViewSwipeDecorator.Builder(
                        c,
                        recyclerView,
                        viewHolder,
                        dX,
                        dY,
                        actionState,
                        isCurrentlyActive
                    )
                        .addSwipeRightBackgroundColor(context.getColorFromId(R.color.green))
                        .addSwipeRightActionIcon(R.drawable.baseline_local_post_office_24)
                        .addSwipeRightLabel(if (card.status == Constants.CARD_STATUS_RECEIVED) "Delivered" else "Received")
                        .setSwipeRightLabelColor(context.getColor(R.color.white))
                        .create()
                        .decorate()
                    super.onChildDraw(
                        c,
                        recyclerView,
                        viewHolder,
                        dX,
                        dY,
                        actionState,
                        isCurrentlyActive
                    )
                }
            }
        }

        val itemTouchHelper = ItemTouchHelper(simpleCallback)

        itemTouchHelper.attachToRecyclerView(recyclerView)
    }
}