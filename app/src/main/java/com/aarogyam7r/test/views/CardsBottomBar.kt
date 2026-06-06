package com.aarogyam7r.test.views

import android.content.Context
import android.util.AttributeSet
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.aarogyam7r.test.R
import com.aarogyam7r.test.models.cards.CardsCount
import com.aarogyam7r.test.paging.cards.CardsPagingSource
import com.aarogyam7r.test.utils.enums.CardsDataType
import com.aarogyam7r.test.utils.getColorFromId

class CardsBottomBar(context: Context, attrs: AttributeSet): FrameLayout(context, attrs) {

    private val incompleteBtn: LinearLayout
    private val submittedBtn: LinearLayout
    private val receivedBtn: LinearLayout
    private val discardedBtn: LinearLayout
    private val otherBtn: LinearLayout

    private val incompleteCardsCount: TextView
    private val submittedCardsCount: TextView
    private val receivedCardsCount: TextView
    private val discardedCardsCount: TextView
    private val otherCardsCount: TextView

    private var listener: BottomBarSelectionListener? = null

    init {
        inflate(getContext(), R.layout.cards_bottom_bar_layout, this)

        incompleteBtn = findViewById(R.id.incompleteBtn)
        submittedBtn = findViewById(R.id.submittedBtn)
        receivedBtn = findViewById(R.id.receivedBtn)
        discardedBtn = findViewById(R.id.discardedBtn)
        otherBtn = findViewById(R.id.otherBtn)

        incompleteCardsCount = findViewById(R.id.incompleteCardsCount)
        submittedCardsCount = findViewById(R.id.submittedCardsCount)
        receivedCardsCount = findViewById(R.id.receivedCardsCount)
        discardedCardsCount = findViewById(R.id.discardedCardsCount)
        otherCardsCount = findViewById(R.id.otherCardsCount)

        incompleteBtn.setOnClickListener {
            listener?.onSelected(CardsDataType.INCOMPLETE)
        }

        submittedBtn.setOnClickListener {
            listener?.onSelected(CardsDataType.SUBMITTED)
        }

        receivedBtn.setOnClickListener {
            listener?.onSelected(CardsDataType.RECEIVED)
        }

        discardedBtn.setOnClickListener {
            listener?.onSelected(CardsDataType.DISCARDED)
        }

        otherBtn.setOnClickListener {
            listener?.onSelected(CardsDataType.OTHER)
        }
    }

    interface BottomBarSelectionListener {
        fun onSelected(dataType: CardsDataType)
    }

    fun setSelectionListener(callback: (CardsDataType) -> Unit) {
        listener = object : BottomBarSelectionListener {
            override fun onSelected(dataType: CardsDataType) {
                callback(dataType)
            }
        }
    }

    fun setSelection(dataType: CardsDataType) {
        when (dataType) {
            CardsDataType.INCOMPLETE -> incompleteLayoutVisible()
            CardsDataType.SUBMITTED -> submittedLayoutVisible()
            CardsDataType.RECEIVED -> receivedLayoutVisible()
            CardsDataType.DISCARDED -> discardedLayoutVisible()
            CardsDataType.OTHER -> otherLayoutVisible()
            CardsDataType.DELIVERED -> {}
            CardsDataType.PENDING -> {}
            CardsDataType.ALL -> {}
        }
    }

    fun setCardsCount(data: CardsCount) {
        incompleteCardsCount.text = data.incomplete.toString()
        submittedCardsCount.text = data.submitted.toString()
        receivedCardsCount.text = data.received.toString()
        discardedCardsCount.text = data.discarded.toString()
        otherCardsCount.text = data.others.toString()

        incompleteCardsCount.alpha = data.textAlpha
        submittedCardsCount.alpha = data.textAlpha
        receivedCardsCount.alpha = data.textAlpha
        discardedCardsCount.alpha = data.textAlpha
        otherCardsCount.alpha = data.textAlpha
    }

    private fun incompleteLayoutVisible() {
        incompleteBtn.setBackgroundColor(resources.getColorFromId(R.color.cream))
        submittedBtn.setBackgroundColor(resources.getColorFromId(R.color.gray))
        receivedBtn.setBackgroundColor(resources.getColorFromId(R.color.gray))
        discardedBtn.setBackgroundColor(resources.getColorFromId(R.color.gray))
        otherBtn.setBackgroundColor(resources.getColorFromId(R.color.gray))
    }

    private fun submittedLayoutVisible() {
        incompleteBtn.setBackgroundColor(resources.getColorFromId(R.color.gray))
        submittedBtn.setBackgroundColor(resources.getColorFromId(R.color.cream))
        receivedBtn.setBackgroundColor(resources.getColorFromId(R.color.gray))
        discardedBtn.setBackgroundColor(resources.getColorFromId(R.color.gray))
        otherBtn.setBackgroundColor(resources.getColorFromId(R.color.gray))
    }

    private fun receivedLayoutVisible() {
        incompleteBtn.setBackgroundColor(resources.getColorFromId(R.color.gray))
        submittedBtn.setBackgroundColor(resources.getColorFromId(R.color.gray))
        receivedBtn.setBackgroundColor(resources.getColorFromId(R.color.cream))
        discardedBtn.setBackgroundColor(resources.getColorFromId(R.color.gray))
        otherBtn.setBackgroundColor(resources.getColorFromId(R.color.gray))
    }

    private fun discardedLayoutVisible() {
        incompleteBtn.setBackgroundColor(resources.getColorFromId(R.color.gray))
        submittedBtn.setBackgroundColor(resources.getColorFromId(R.color.gray))
        receivedBtn.setBackgroundColor(resources.getColorFromId(R.color.gray))
        discardedBtn.setBackgroundColor(resources.getColorFromId(R.color.cream))
        otherBtn.setBackgroundColor(resources.getColorFromId(R.color.gray))
    }

    private fun otherLayoutVisible() {
        incompleteBtn.setBackgroundColor(resources.getColorFromId(R.color.gray))
        submittedBtn.setBackgroundColor(resources.getColorFromId(R.color.gray))
        receivedBtn.setBackgroundColor(resources.getColorFromId(R.color.gray))
        discardedBtn.setBackgroundColor(resources.getColorFromId(R.color.gray))
        otherBtn.setBackgroundColor(resources.getColorFromId(R.color.cream))
    }
}