package com.example.letstrypoker.game

import com.example.letstrypoker.models.Player

class PlayerManager {
    private val players = mutableListOf<Player>()
    private var currentPlayerIndex = 0
    
    fun addPlayer(name: String): Player {
        val player = Player(
            id = players.size + 1,
            name = name,
            chips = 1000
        )
        players.add(player)
        return player
    }
    
    fun getPlayers(): List<Player> {
        return players.toList()
    }
    
    fun getCurrentPlayer(): Player? {
        return if (players.isNotEmpty()) players[currentPlayerIndex] else null
    }
    
    fun getCurrentPlayerIndex(): Int {
        return currentPlayerIndex
    }
    
    fun switchToNextPlayer() {
        if (players.isNotEmpty()) {
            currentPlayerIndex = (currentPlayerIndex + 1) % players.size
        }
    }
    
    fun switchToPlayer(playerId: Int) {
        val index = players.indexOfFirst { it.id == playerId }
        if (index != -1) {
            currentPlayerIndex = index
        }
    }
    
    fun getPlayerById(id: Int): Player? {
        return players.find { it.id == id }
    }
    
    fun getPlayerCount(): Int {
        return players.size
    }
    
    fun getActivePlayers(): List<Player> {
        return players.filter { it.isActive() }
    }
    
    fun resetAllPlayers() {
        players.forEach { it.resetForNewHand() }
        currentPlayerIndex = 0
    }
    
    fun clearPlayers() {
        players.clear()
        currentPlayerIndex = 0
    }
    
    fun isPlayerTurn(playerId: Int): Boolean {
        val currentPlayer = getCurrentPlayer()
        return currentPlayer?.id == playerId
    }
    
    fun getPlayerNames(): List<String> {
        return players.map { it.name }
    }
    
    fun getPlayerChips(): Map<Int, Int> {
        return players.associate { it.id to it.chips }
    }
}
