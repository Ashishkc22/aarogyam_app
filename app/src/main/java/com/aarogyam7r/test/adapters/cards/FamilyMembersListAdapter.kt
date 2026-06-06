package com.aarogyam7r.test.adapters.cards

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.aarogyam7r.test.R
import com.aarogyam7r.test.activities.AddCard
import com.aarogyam7r.test.databinding.RowFamilyMemberBinding
import com.aarogyam7r.test.models.cards.CardFamilyMember
import com.aarogyam7r.test.recyclerview.CommonViewHolder
import java.util.Collections

class FamilyMembersListAdapter(private val context: Context) : RecyclerView.Adapter<ViewHolder>() {

    private val dataList = ArrayList<CardFamilyMember>()
    private val inflater = LayoutInflater.from(context)

    @SuppressLint("NotifyDataSetChanged")
    fun setData(dataList: List<CardFamilyMember>) {
        this.dataList.clear()
        this.dataList.addAll(dataList)
        notifyDataSetChanged()
        (context as? AddCard)?.calculateMinimumAmount()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun addMember(member: CardFamilyMember) {
        this.dataList.add(member)
        notifyDataSetChanged()
        (context as? AddCard)?.calculateMinimumAmount()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun removeMember(position: Int) {
        this.dataList.removeAt(position)
        notifyDataSetChanged()
    }

    fun getMembers(): ArrayList<CardFamilyMember> {
        return dataList
    }

    fun getMembersCount(): Int {
        return dataList.size
    }

    fun isFirstNameSame(name: String): Boolean {
        var pMemberName = name
        if (pMemberName.contains(" ")) {
            pMemberName = pMemberName.split(" ")[0]
        }

        var isFirstNameSame = false

        for (member in dataList) {
            var memberName = member.name
            if (memberName.contains(" ")) {
                memberName = memberName.split(" ")[0]
            }
            if (pMemberName.equals(memberName, true)) {
                isFirstNameSame = true
                break
            }
        }

        return isFirstNameSame
    }

    fun onMove(
        recyclerView: RecyclerView,
        viewHolder: ViewHolder,
        target: ViewHolder
    ) {
        val fromPosition = viewHolder.bindingAdapterPosition
        val toPosition = target.bindingAdapterPosition

        if (toPosition != 0 && fromPosition != toPosition) {
            Collections.swap(dataList, (fromPosition - 1).coerceAtLeast(0), (toPosition - 1).coerceAtLeast(0))

            recyclerView.adapter!!.notifyItemMoved(fromPosition, toPosition)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        when(viewType) {
            VIEW_TYPE_HEADER -> {
                val view = inflater.inflate(R.layout.header_family_members, parent, false)
                return CommonViewHolder(view)
            }

            else -> {
                val view = inflater.inflate(R.layout.row_family_member, parent, false)
                return MainViewHolder(view)
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        if (dataList.isNotEmpty() && position == 0) {
            return VIEW_TYPE_HEADER
        }

        return VIEW_TYPE_MAIN
    }

    override fun getItemCount(): Int {
        return if (dataList.isNotEmpty()) {
            dataList.size + 1
        } else {
            0
        }
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        if (holder is MainViewHolder) {
            holder.bindData((position - 1).coerceAtLeast(0))
        }
    }

    inner class MainViewHolder(itemView: View) : ViewHolder(itemView) {
        private val binding = RowFamilyMemberBinding.bind(itemView)

        @SuppressLint("NotifyDataSetChanged")
        fun bindData(position: Int) {
            val data = dataList[position]

            binding.tvName.text = data.name
            binding.tvYob.text = data.birth_year
            binding.tvGender.text = data.gender
            binding.tvRelation.text = data.relation

            binding.btnDelete.setOnClickListener {
                dataList.removeAt(position)
                notifyDataSetChanged()
                (context as? AddCard)?.calculateMinimumAmount()
            }
        }
    }

    companion object {
        private const val VIEW_TYPE_HEADER = 0
        const val VIEW_TYPE_MAIN = 1
    }
}