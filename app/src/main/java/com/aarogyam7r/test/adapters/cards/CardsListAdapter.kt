package com.aarogyam7r.test.adapters.cards

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.aarogyam7r.test.R
import com.aarogyam7r.test.interfaces.CardsAdapterListener
import com.aarogyam7r.test.models.cards.CardsData
import com.aarogyam7r.test.recyclerview.CommonViewHolder
import com.aarogyam7r.test.recyclerview.viewholders.DateHeaderViewHolder

class CardsListAdapter(private val context: Context) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val inflater = LayoutInflater.from(context)
    private var cardsListener: CardsAdapterListener? = null

    private val dataList = ArrayList<CardsData>()

    @SuppressLint("NotifyDataSetChanged")
    fun setData(dataList: List<CardsData>) {
        this.dataList.clear()
        this.dataList.addAll(dataList)
        notifyDataSetChanged()
    }

    fun setCardsListener(cardsListener: CardsAdapterListener) {
        this.cardsListener = cardsListener
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (position != dataList.size) {
            if (holder is DateHeaderViewHolder) {
                holder.bindData(dataList[position], true)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        when(viewType) {
            VIEW_TYPE_NO_MORE_DATA -> {
                val view = inflater.inflate(R.layout.footer_no_more_data, parent, false)
                return CommonViewHolder(view)
            }

            else -> {
                val view = inflater.inflate(R.layout.list_card_date_item, parent, false)
                return DateHeaderViewHolder(context, view, cardsListener)
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        if (position == dataList.size) {
            return VIEW_TYPE_NO_MORE_DATA
        }

        return VIEW_TYPE_CARDS
    }

    override fun getItemCount(): Int {
        return dataList.size + 1
    }

    companion object {
        const val VIEW_TYPE_CARDS = 1
        private const val VIEW_TYPE_NO_MORE_DATA = 3
    }
}