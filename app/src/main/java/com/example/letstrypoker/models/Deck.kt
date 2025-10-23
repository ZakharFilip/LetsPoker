package com.example.letstrypoker.models

import kotlin.random.Random

class Deck {
    private val cards: MutableList<Card> = mutableListOf()
    
    init {
        initializeDeck()
    }
    
    private fun initializeDeck() {
        cards.clear()
        for (suit in Suit.values()) {
            for (rank in Rank.values()) {
                cards.add(Card(suit, rank))
            }
        }
    }
    
    fun shuffle() {
        cards.shuffle(Random)
    }
    
    fun dealCard(): Card? {
        return if (cards.isNotEmpty()) {
            cards.removeAt(0)
        } else {
            null
        }
    }
    
    fun dealCards(count: Int): List<Card> {
        val dealtCards = mutableListOf<Card>()
        repeat(count) {
            dealCard()?.let { card ->
                dealtCards.add(card)
            }
        }
        return dealtCards
    }
    
    fun reset() {
        initializeDeck()
        shuffle()
    }
    
    fun getRemainingCards(): Int {
        return cards.size
    }
    
    fun isEmpty(): Boolean {
        return cards.isEmpty()
    }
    
    fun getCards(): List<Card> {
        return cards.toList()
    }
}
