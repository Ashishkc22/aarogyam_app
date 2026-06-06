package com.aarogyam7r.test.paging

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.paging.LoadState
import androidx.paging.LoadStateAdapter
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.aarogyam7r.test.R
import com.aarogyam7r.test.databinding.RowPagingLoaderBinding

class PagingLoaderAdapter(
    private val onRetryClickListener: OnRetryClickListener
) : LoadStateAdapter<ViewHolder>() {

    interface OnRetryClickListener {
        fun onRetryClick()
    }

    override fun onBindViewHolder(holder: ViewHolder, loadState: LoadState) {
        if (holder is MainViewHolder) {
            holder.bindData(loadState)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, loadState: LoadState): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.row_paging_loader, parent, false)
        return MainViewHolder(view)
    }

    inner class MainViewHolder(itemView: View) : ViewHolder(itemView) {
        private val binding = RowPagingLoaderBinding.bind(itemView)

        fun bindData(loadState: LoadState) {
            when(loadState) {
                is LoadState.Loading -> {
                    binding.llLoading.visibility = View.VISIBLE
                    binding.llError.visibility = View.GONE
                    binding.llNoMoreData.visibility = View.GONE
                }

                is LoadState.Error -> {
                    binding.llLoading.visibility = View.GONE
                    binding.llError.visibility = View.VISIBLE
                    binding.llNoMoreData.visibility = View.GONE
                }

                is LoadState.NotLoading -> {
                    binding.llLoading.visibility = View.GONE
                    binding.llError.visibility = View.GONE
                    binding.llNoMoreData.visibility = View.VISIBLE
                }
            }

            binding.btnTryAgain.setOnClickListener {
                onRetryClickListener.onRetryClick()
            }
        }
    }
}