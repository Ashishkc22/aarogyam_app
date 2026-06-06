package com.aarogyam7r.test.adapters.leaderboard

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.aarogyam7r.test.R
import com.aarogyam7r.test.helpers.UserDetails
import com.aarogyam7r.test.models.leaderboard.MemberLeaderboardData

class LeaderboardListAdapter(
    private val context: Context
) :
    RecyclerView.Adapter<LeaderboardListAdapter.MyViewHolder>() {

    private var typeface = ResourcesCompat.getFont(context, R.font.outfit_medium)
    private var dataList = ArrayList<MemberLeaderboardData>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val view = inflater.inflate(R.layout.list_leaderboard_item, parent, false)
        return MyViewHolder(view)
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setData(dataList: List<MemberLeaderboardData>) {
        this.dataList.clear()
        this.dataList.addAll(dataList)
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int {
        return dataList.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val data = dataList[position]

        holder.rankTxtView.text = data.rank.toString()
        holder.nameTxtView.text = capitalizeWords(data.name)
        holder.locationTxtView.text = data.location
        holder.scoreTxtView.text = data.score.toString()
        holder.ratioTxtView.text =
            Math.round(data.ratio.toFloat()).toString() + "%"

        val ratioInt = Math.round(data.ratio.toFloat())
        if (ratioInt > 80) {
            holder.ratioTxtView.setTextColor(context.resources.getColor(R.color.green))
        } else if (ratioInt in 71..80) {
            holder.ratioTxtView.setTextColor(context.resources.getColor(R.color.transparent_yellow))
        } else if (ratioInt in 61..70) {
            holder.ratioTxtView.setTextColor(context.resources.getColor(R.color.light_red))
        } else {
            holder.ratioTxtView.setTextColor(context.resources.getColor(R.color.red))
        }

        if (position == 0) {
            holder.topLayout.setBackgroundColor(context.resources.getColor(R.color.pale))
            holder.nameTxtView.typeface = typeface
            holder.nameTxtView.textSize = 14f
            holder.locationTxtView.typeface = typeface
            holder.locationTxtView.textSize = 14f
            holder.scoreTxtView.typeface = typeface
            holder.scoreTxtView.textSize = 14f
            holder.ratioTxtView.typeface = typeface
            holder.ratioTxtView.textSize = 14f
            holder.rankTxtView.typeface = typeface
            holder.rankTxtView.textSize = 14f
        } else if (position == 1) {
            holder.topLayout.setBackgroundColor(context.resources.getColor(R.color.cream))
            holder.nameTxtView.typeface = typeface
            holder.nameTxtView.textSize = 14f
            holder.locationTxtView.typeface = typeface
            holder.locationTxtView.textSize = 14f
            holder.scoreTxtView.typeface = typeface
            holder.scoreTxtView.textSize = 14f
            holder.ratioTxtView.typeface = typeface
            holder.ratioTxtView.textSize = 14f
            holder.rankTxtView.typeface = typeface
            holder.rankTxtView.textSize = 14f
        } else if (position == 2) {
            holder.topLayout.setBackgroundColor(context.resources.getColor(R.color.light_yellow))
            holder.nameTxtView.typeface = typeface
            holder.nameTxtView.textSize = 14f
            holder.locationTxtView.typeface = typeface
            holder.locationTxtView.textSize = 14f
            holder.scoreTxtView.typeface = typeface
            holder.scoreTxtView.textSize = 14f
            holder.ratioTxtView.typeface = typeface
            holder.ratioTxtView.textSize = 14f
            holder.rankTxtView.typeface = typeface
            holder.rankTxtView.textSize = 14f
        } else {
            holder.nameTxtView.typeface = null
            holder.nameTxtView.textSize = 12f
            holder.locationTxtView.typeface = null
            holder.locationTxtView.textSize = 12f
            holder.scoreTxtView.typeface = null
            holder.scoreTxtView.textSize = 12f
            holder.ratioTxtView.typeface = null
            holder.ratioTxtView.textSize = 12f
            holder.rankTxtView.typeface = null
            holder.rankTxtView.textSize = 12f
            if (data.uid == UserDetails.getUid()) {
                holder.topLayout.setBackgroundColor(context.resources.getColor(R.color.gray))
            } else {
                holder.topLayout.setBackgroundColor(context.resources.getColor(R.color.white))
            }
        }
    }

    private fun capitalizeWords(input: String): String {
        val output = StringBuilder()
        var capitalizeNext = true

        for (char in input.toCharArray()) {
            var c = char
            if (Character.isWhitespace(char)) {
                capitalizeNext = true
            } else if (capitalizeNext) {
                c = c.uppercaseChar()
                capitalizeNext = false
            }

            output.append(c)
        }

        return output.toString()
    }

    inner class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var rankTxtView: TextView = itemView.findViewById(R.id.rankTxtView)
        var nameTxtView: TextView = itemView.findViewById(R.id.nameTxtView)
        var locationTxtView: TextView = itemView.findViewById(R.id.locationTxtView)
        var scoreTxtView: TextView = itemView.findViewById(R.id.scoreTxtView)
        var ratioTxtView: TextView = itemView.findViewById(R.id.ratioTxtView)
        var topLayout: LinearLayout = itemView.findViewById(R.id.topLayout)
    }
}
