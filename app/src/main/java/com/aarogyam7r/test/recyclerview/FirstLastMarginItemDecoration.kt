package com.aarogyam7r.test.recyclerview

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class FirstLastMarginItemDecoration(
    private val lastItemMargin: Int,
    private val firstItemMargin: Int
) : RecyclerView.ItemDecoration() {

    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ) {
        val position = parent.getChildAdapterPosition(view)
        val itemCount = state.itemCount

        if (parent.layoutManager is GridLayoutManager) {
            val layoutManager = parent.layoutManager as GridLayoutManager
            val spanCount = layoutManager.spanCount
            val row = position / spanCount
            val lastRow = (itemCount - 1) / spanCount
            val isLastRow = row == lastRow
            val isLastItem = position == itemCount - 1

            if (isLastRow || isLastItem) {
                outRect.bottom = lastItemMargin
            } else {
                outRect.bottom = 0
            }
        } else {
            // Linear layout manager
            if (position == itemCount - 1) {
                outRect.bottom = lastItemMargin
            } else {
                outRect.bottom = 0
            }
        }
    }
}