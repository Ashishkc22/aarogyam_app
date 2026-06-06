package com.aarogyam7r.test.adapters.address

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Filter
import android.widget.TextView
import com.aarogyam7r.test.R
import com.aarogyam7r.test.models.address.Location

class AddressDropdownListAdapter(context: Context) : ArrayAdapter<Location>(context, 0) {

    private var dataList = ArrayList<Location>()
    private val allDataList = ArrayList<Location>()
    private val inflater = LayoutInflater.from(context)

    fun setData(dataList: List<Location>) {
        this.dataList.clear()
        this.dataList.addAll(dataList)
        this.allDataList.addAll(dataList)
        notifyDataSetChanged()
    }

    fun getIdByName(name: String): String? {
        for (item in dataList) {
            if (item.name == name) {
                return item._id
            }
        }

        return null
    }

    override fun getCount(): Int {
        return dataList.size
    }

    override fun getItem(position: Int): Location {
        return dataList[position]
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        var view = convertView
        if (view == null) {
            view = inflater.inflate(R.layout.auto_complete_simple_item, parent, false)
        }
        val textView = view?.findViewById<TextView>(R.id.textView)
        textView?.text = getItem(position).name

        return view!!
    }

    override fun getFilter(): Filter {
        return MyFilter()
    }

    inner class MyFilter : Filter() {
        override fun performFiltering(constraint: CharSequence?): FilterResults {
            val results = FilterResults()
            val newValues = ArrayList<Location>()

            if (constraint.isNullOrEmpty()) {
                newValues.addAll(allDataList)
            } else {
                val query = constraint.toString().lowercase()

                for (item in allDataList) {
                    if (item.name.contains(query)) {
                        newValues.add(item)
                    }
                }
            }

            results.values = newValues
            results.count = newValues.size

            return results
        }

        override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
            if (results?.values != null) {
                dataList = results.values as ArrayList<Location>
            } else {
                dataList.clear()
            }

            if ((results?.count ?: 0) > 0) {
                notifyDataSetChanged()
            } else {
                notifyDataSetInvalidated()
            }
        }

    }
}