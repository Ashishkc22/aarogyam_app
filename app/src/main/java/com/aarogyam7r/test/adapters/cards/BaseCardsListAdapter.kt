package com.aarogyam7r.test.adapters.cards

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.aarogyam7r.test.R
import com.aarogyam7r.test.interfaces.CardsAdapterListener
import com.aarogyam7r.test.models.cards.Card
import com.aarogyam7r.test.recyclerview.viewholders.CardViewHolder

class BaseCardsListAdapter(
    context: Context,
    _dataList: List<Card>? = null,
    private val listener: CardsAdapterListener? = null,
    private val layoutRes: Int? = null
) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val inflater = LayoutInflater.from(context)
    private val dataList = ArrayList<Card>()

    init {
        if (_dataList != null) {
            dataList.addAll(_dataList)
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setData(dataList: List<Card>) {
        this.dataList.clear()
        this.dataList.addAll(dataList)
        notifyDataSetChanged()
    }

    fun getCardAtPosition(position: Int): Card {
        return dataList[position]
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val view = inflater.inflate(layoutRes ?: R.layout.row_card_new_ui, parent, false)
        return CardViewHolder(view, listener)
    }

    override fun getItemCount(): Int {
        return dataList.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is CardViewHolder) {
            holder.bindData(dataList[position])
        }
    }
}