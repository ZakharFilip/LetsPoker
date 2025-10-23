package com.example.letstrypoker.game

import com.example.letstrypoker.models.Card
import com.example.letstrypoker.models.Deck
import com.example.letstrypoker.models.Player

class GameManager {
    private val deck = Deck()
    private val playerManager = PlayerManager()
    private val tableCards = mutableListOf<Card>()
    private var pot = 0
    private var currentBet = 0
    private var gamePhase = GamePhase.WAITING_FOR_PLAYERS
    
    enum class GamePhase {
        WAITING_FOR_PLAYERS,
        DEALING_CARDS,
        PREFLOP,
        FLOP,
        TURN,
        RIVER,
        SHOWDOWN,
        HAND_FINISHED
    }
    
    fun addPlayer(name: String): Player {
        return playerManager.addPlayer(name)
    }
    
    fun getPlayers(): List<Player> {
        return playerManager.getPlayers()
    }
    
    fun getCurrentPlayer(): Player? {
        return playerManager.getCurrentPlayer()
    }
    
    fun getTableCards(): List<Card> {
        return tableCards.toList()
    }
    
    fun getPot(): Int {
        return pot
    }
    
    fun getCurrentBet(): Int {
        return currentBet
    }
    
    fun getGamePhase(): GamePhase {
        return gamePhase
    }
    
    fun getPlayerCount(): Int {
        return playerManager.getPlayerCount()
    }
    
    fun startNewHand() {
        if (playerManager.getPlayerCount() < 2) return
        
        // Сброс состояния для новой раздачи
        deck.reset()
        tableCards.clear()
        pot = 0
        currentBet = 0
        gamePhase = GamePhase.DEALING_CARDS
        
        // Сброс игроков
        playerManager.resetAllPlayers()
        
        // Раздача карт игрокам
        dealPlayerCards()
        
        gamePhase = GamePhase.PREFLOP
    }
    
    private fun dealPlayerCards() {
        val players = playerManager.getPlayers()
        // Раздаем по 2 карты каждому игроку
        repeat(2) {
            players.forEach { player ->
                deck.dealCard()?.let { card ->
                    player.addCard(card)
                }
            }
        }
    }
    
    fun dealFlop() {
        if (gamePhase != GamePhase.PREFLOP) return
        
        // Сжигаем одну карту
        deck.dealCard()
        
        // Раздаем 3 карты на стол
        repeat(3) {
            deck.dealCard()?.let { card ->
                tableCards.add(card)
            }
        }
        
        gamePhase = GamePhase.FLOP
    }
    
    fun dealTurn() {
        if (gamePhase != GamePhase.FLOP) return
        
        // Сжигаем одну карту
        deck.dealCard()
        
        // Раздаем одну карту на стол
        deck.dealCard()?.let { card ->
            tableCards.add(card)
        }
        
        gamePhase = GamePhase.TURN
    }
    
    fun dealRiver() {
        if (gamePhase != GamePhase.TURN) return
        
        // Сжигаем одну карту
        deck.dealCard()
        
        // Раздаем одну карту на стол
        deck.dealCard()?.let { card ->
            tableCards.add(card)
        }
        
        gamePhase = GamePhase.RIVER
    }
    
    fun switchToNextPlayer() {
        playerManager.switchToNextPlayer()
    }
    
    fun switchToPlayer(playerId: Int) {
        playerManager.switchToPlayer(playerId)
    }
    
    fun getActivePlayers(): List<Player> {
        return playerManager.getActivePlayers()
    }
    
    fun getRemainingCards(): Int {
        return deck.getRemainingCards()
    }
    
    fun isHandFinished(): Boolean {
        val activePlayers = getActivePlayers()
        return activePlayers.size <= 1 || gamePhase == GamePhase.HAND_FINISHED
    }
    
    fun finishHand() {
        gamePhase = GamePhase.HAND_FINISHED
    }
    
    fun resetGame() {
        playerManager.clearPlayers()
        tableCards.clear()
        pot = 0
        currentBet = 0
        gamePhase = GamePhase.WAITING_FOR_PLAYERS
        deck.reset()
    }
    
    fun getPlayerById(id: Int): Player? {
        return playerManager.getPlayerById(id)
    }
    
    fun getPlayerCards(playerId: Int): List<Card> {
        return getPlayerById(playerId)?.cards ?: emptyList()
    }
    
    fun getTableCardsDisplay(): String {
        return tableCards.joinToString(", ") { it.toString() }
    }
    
    fun getCurrentPlayerId(): Int {
        return getCurrentPlayer()?.id ?: 0
    }
    
    fun isPlayerTurn(playerId: Int): Boolean {
        return playerManager.isPlayerTurn(playerId)
    }
    
    fun getPlayerNames(): List<String> {
        return playerManager.getPlayerNames()
    }
    
    fun getPlayerChips(): Map<Int, Int> {
        return playerManager.getPlayerChips()
    }
}
