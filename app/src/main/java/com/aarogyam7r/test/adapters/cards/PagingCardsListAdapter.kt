package com.aarogyam7r.test.adapters.cards

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.aarogyam7r.test.R
import com.aarogyam7r.test.databinding.RowDateHeaderBinding
import com.aarogyam7r.test.interfaces.CardsAdapterListener
import com.aarogyam7r.test.models.cards.CardsData
import com.aarogyam7r.test.recyclerview.StickyHeaderItemDecorator
import com.aarogyam7r.test.recyclerview.viewholders.DateHeaderViewHolder
import com.aarogyam7r.test.utils.getDrawableFromId

class PagingCardsListAdapter(private val context: Context) :
    PagingDataAdapter<CardsData, ViewHolder>(COMPARATOR), StickyHeaderItemDecorator.StickyHeaderInterface {

    private val inflater = LayoutInflater.from(context)
    private var cardsListener: CardsAdapterListener? = null

    override fun isHeader(itemPosition: Int): Boolean {
        return true
    }

    fun setCardsListener(cardsListener: CardsAdapterListener) {
        this.cardsListener = cardsListener
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        try {
            if (holder is DateHeaderViewHolder) {
                if (getItem(position) != null) {
                    holder.bindData(getItem(position)!!, false)
                }
            } else if (holder is StickyHeaderViewHolder) {
                if (getItem(position) != null) {
                    holder.bindData(position)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        if(viewType == VIEW_TYPE_STICKY_HEADER) {
            val view = inflater.inflate(R.layout.row_date_header, parent, false)
            return StickyHeaderViewHolder(view)
        } else {
            val view = inflater.inflate(R.layout.list_card_date_item, parent, false)
            return DateHeaderViewHolder(context, view, cardsListener)
        }
    }

    companion object {
        private val COMPARATOR = object : DiffUtil.ItemCallback<CardsData>() {
            override fun areItemsTheSame(oldItem: CardsData, newItem: CardsData): Boolean {
                return oldItem.date == newItem.date
            }

            override fun areContentsTheSame(oldItem: CardsData, newItem: CardsData): Boolean {
                return oldItem == newItem
            }
        }

        const val VIEW_TYPE_STICKY_HEADER = 1
    }

    inner class StickyHeaderViewHolder(itemView: View) : ViewHolder(itemView) {
        private val binding = RowDateHeaderBinding.bind(itemView)

        fun bindData(position: Int) {
            val data = getItem(position)!!

            if (data.areCardsHidden) {
                hideViews()
            } else {
                showViews()
            }

            binding.headerLayout.setOnClickListener {
                data.areCardsHidden = !data.areCardsHidden
                cardsListener?.refreshHeaders()
                notifyItemChanged(position)
            }

            binding.tvDate.text = String.format("%s (%s)", data.date, data.count)
        }

        private fun hideViews() {
            binding.tvHideShow.text = "Show"
            binding.ivHideShow.setImageDrawable(
                context.getDrawableFromId(R.drawable.ic_baseline_keyboard_arrow_down_24)
            )
        }

        private fun showViews() {
            binding.tvHideShow.text = "Hide"
            binding.ivHideShow.setImageDrawable(
                context.getDrawableFromId(R.drawable.ic_baseline_keyboard_arrow_up_24)
            )
        }
    }
}