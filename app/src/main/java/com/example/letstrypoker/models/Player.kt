package com.example.letstrypoker.models

enum class PlayerStatus {
    ACTIVE,     // Активный игрок
    FOLDED,     // Сложил карты
    ALL_IN,     // Поставил все фишки
    OUT         // Выбыл из игры
}

data class Player(
    val id: Int,
    val name: String,
    var chips: Int = 1000,
    var currentBet: Int = 0,
    var totalBet: Int = 0,
    var status: PlayerStatus = PlayerStatus.ACTIVE,
    val cards: MutableList<Card> = mutableListOf()
) {
    fun addCard(card: Card) {
        cards.add(card)
    }
    
    fun clearCards() {
        cards.clear()
    }
    
    fun bet(amount: Int): Boolean {
        if (amount > chips) {
            return false
        }
        chips -= amount
        currentBet += amount
        totalBet += amount
        return true
    }
    
    fun fold() {
        status = PlayerStatus.FOLDED
        clearCards()
    }
    
    fun resetForNewHand() {
        currentBet = 0
        totalBet = 0
        status = PlayerStatus.ACTIVE
        clearCards()
    }
    
    fun isActive(): Boolean {
        return status == PlayerStatus.ACTIVE && chips > 0
    }
    
    fun getCardsDisplay(): String {
        return cards.joinToString(", ") { it.toString() }
    }
    
    fun getCardsCount(): Int {
        return cards.size
    }
}
