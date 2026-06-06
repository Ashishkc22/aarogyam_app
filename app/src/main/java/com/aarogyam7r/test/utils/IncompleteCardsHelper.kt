package com.aarogyam7r.test.utils

import com.aarogyam7r.test.models.cards.Card
import com.aarogyam7r.test.models.cards.CardsData
import com.aarogyam7r.test.models.cards.CardsDataList
import java.text.SimpleDateFormat
import java.util.ArrayList
import java.util.Date
import java.util.Locale

object IncompleteCardsHelper {

    fun transformToCardsDataList(pagingData: List<Card>, totalPages: Int, currentPage: Int): CardsDataList {
        // Group the cards by created_at date or format as needed
        val groupedData = mutableMapOf<String, MutableList<Card>>()

        // Collect cards into groups based on date
        pagingData.forEach { card ->
            val dateFormat = SimpleDateFormat("EEE d MMM yyyy", Locale.getDefault())
            val date = dateFormat.format(Date(card.created_at))

            if (groupedData[date] == null) {
                groupedData[date] = mutableListOf()
            }
            groupedData[date]?.add(card)
        }

        val cardsList = ArrayList<Card>()

        groupedData.forEach { (date, cards) ->
            // Add the date header to the unified list
//            unifiedList.add(ListItem.DateHeader(date))
            cardsList.add(
                Card(
                0, "", "", "", "", "", 0, "", "",null, null, null,
                    "", "", 0, 0, "", "", null, "", "", "", "","", "", null, "", null, "", null, null, date
            )
            )

            // Add all cards for this date to the unified list
            cards.forEach { card ->
                cardsList.add(card)
            }
        }

        // Transform the grouped data into CardsData format
        val dataList = groupedData.map { (date, cards) ->
            CardsData(
                count = cards.size,
                data = cards,
                date = date
            )
        }

        return CardsDataList(
            status = "success",
            page_number = currentPage.toString(), // Set to the actual page number
            total_pages = totalPages, // Set total pages calculated from DB
            data = ArrayList(dataList)
        )
    }

    fun calculateTotalPages(totalItems: Int, itemsPerPage: Int): Int {
        return if (itemsPerPage > 0) {
            (totalItems + itemsPerPage - 1) / itemsPerPage // Rounded up division
        } else {
            0
        }
    }
}