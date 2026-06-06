package com.aarogyam7r.test.adapters

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import com.aarogyam7r.test.R
import com.aarogyam7r.test.utils.getColorFromId

class CustomSpinnerAdapter(
    mContext: Context,
    resource: Int,
    mData: List<String>,
) : ArrayAdapter<String?>(
    mContext, resource, mData
) {
    private val mFont: Typeface? = ResourcesCompat.getFont(mContext, R.font.outfit_regular)

    private var mSelectedIndex = -1

    fun setSelection(position: Int) {
        mSelectedIndex = position
        notifyDataSetChanged()
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = super.getView(position, convertView, parent) as TextView
        view.typeface = mFont
        return view
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = super.getDropDownView(position, convertView, parent) as TextView
        view.typeface = mFont

        if (position == mSelectedIndex) {
            view.setBackgroundColor(context.getColorFromId(R.color.dropDownColor))
        } else {
            view.setBackgroundColor(Color.TRANSPARENT)
        }

        return view
    }
}