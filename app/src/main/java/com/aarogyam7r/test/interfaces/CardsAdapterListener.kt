package com.aarogyam7r.test.interfaces

import com.aarogyam7r.test.models.cards.Card

interface CardsAdapterListener {
    fun onEditCard(card: Card) {}
    fun updateCardStatus(card: Card, newStatus: String) {}
    fun searchLinkedCards(query: String) {}
    fun refreshHeaders() {}
}