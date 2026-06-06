package com.aarogyam7r.test.adapters.cards

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.aarogyam7r.test.R
import com.aarogyam7r.test.databinding.RowScannedCardBinding
import com.aarogyam7r.test.models.cards.Card

class ScannedCardsListAdapter(
    context: Context
) : RecyclerView.Adapter<ViewHolder>() {

    private val dataList = ArrayList<Card>()
    private val inflater = LayoutInflater.from(context)

    @SuppressLint("NotifyDataSetChanged")
    fun setData(dataList: List<Card>) {
        this.dataList.clear()
        this.dataList.addAll(dataList)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = inflater.inflate(R.layout.row_scanned_card, parent, false)
        return MainViewHolder(view)
    }

    override fun getItemCount(): Int {
        return dataList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        if (holder is MainViewHolder) {
            holder.bindData(position)
        }
    }

    inner class MainViewHolder(itemView: View) : ViewHolder(itemView) {
        private val binding = RowScannedCardBinding.bind(itemView)

        fun bindData(position: Int) {
            val data = dataList[position]

            binding.tvName.text = data.name
            binding.tvUniqueNo.text = data.unique_number
        }
    }

}