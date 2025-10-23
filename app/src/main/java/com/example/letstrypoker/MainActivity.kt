package com.example.letstrypoker

import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.letstrypoker.game.GameManager
import com.example.letstrypoker.models.Card
import com.example.letstrypoker.models.Deck
import com.example.letstrypoker.models.Player

class MainActivity : AppCompatActivity() {
    
    private lateinit var gameManager: GameManager
    private lateinit var deck: Deck
    private lateinit var currentPlayerTextView: TextView
    private lateinit var playerCardsTextView: TextView
    private lateinit var tableCardsTextView: TextView
    private lateinit var remainingCardsTextView: TextView
    private lateinit var cardsContainer: LinearLayout
    private lateinit var gamePhaseTextView: TextView
    private lateinit var potTextView: TextView
    
    private var currentPlayerId = 1
    private var isPlayer1Turn = true
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        
        initializeViews()
        initializeGame()
        setupButtons()
        updateUI()
    }
    
    private fun initializeViews() {
        currentPlayerTextView = findViewById(R.id.currentPlayerTextView)
        playerCardsTextView = findViewById(R.id.playerCardsTextView)
        tableCardsTextView = findViewById(R.id.tableCardsTextView)
        remainingCardsTextView = findViewById(R.id.remainingCardsTextView)
        cardsContainer = findViewById(R.id.cardsContainer)
        gamePhaseTextView = findViewById(R.id.gamePhaseTextView)
        potTextView = findViewById(R.id.potTextView)
    }
    
    private fun initializeGame() {
        gameManager = GameManager()
        deck = Deck()
        
        // Добавляем двух игроков
        gameManager.addPlayer("Игрок 1")
        gameManager.addPlayer("Игрок 2")
        
        deck.shuffle()
        updateRemainingCards()
    }
    
    private fun setupButtons() {
        findViewById<Button>(R.id.dealPlayerCardsButton).setOnClickListener {
            dealPlayerCards()
        }
        
        findViewById<Button>(R.id.resetDeckButton).setOnClickListener {
            resetGame()
        }
        
        findViewById<Button>(R.id.showAllCardsButton).setOnClickListener {
            showAllCards()
        }
        
        findViewById<Button>(R.id.switchPlayerButton).setOnClickListener {
            switchPlayer()
        }
        
        findViewById<Button>(R.id.startNewHandButton).setOnClickListener {
            startNewHand()
        }
        
        findViewById<Button>(R.id.dealFlopButton).setOnClickListener {
            dealFlop()
        }
        
        findViewById<Button>(R.id.dealTurnButton).setOnClickListener {
            dealTurn()
        }
        
        findViewById<Button>(R.id.dealRiverButton).setOnClickListener {
            dealRiver()
        }
    }
    
    private fun dealPlayerCards() {
        val currentPlayer = gameManager.getPlayerById(currentPlayerId)
        if (currentPlayer != null && currentPlayer.getCardsCount() == 0) {
            // Раздаем 2 карты текущему игроку
            repeat(2) {
                deck.dealCard()?.let { card ->
                    currentPlayer.addCard(card)
                }
            }
            updatePlayerCards()
            updateRemainingCards()
        }
    }
    
    private fun dealTableCards() {
        val tableCards = gameManager.getTableCards()
        if (tableCards.isEmpty()) {
            // Раздаем флоп (3 карты)
            gameManager.dealFlop()
        } else if (tableCards.size == 3) {
            // Раздаем терн (1 карта)
            gameManager.dealTurn()
        } else if (tableCards.size == 4) {
            // Раздаем ривер (1 карта)
            gameManager.dealRiver()
        }
        updateTableCards()
        updateRemainingCards()
    }
    
    private fun dealFlop() {
        gameManager.dealFlop()
        updateTableCards()
        updateRemainingCards()
    }
    
    private fun dealTurn() {
        gameManager.dealTurn()
        updateTableCards()
        updateRemainingCards()
    }
    
    private fun dealRiver() {
        gameManager.dealRiver()
        updateTableCards()
        updateRemainingCards()
    }
    
    private fun switchPlayer() {
        isPlayer1Turn = !isPlayer1Turn
        currentPlayerId = if (isPlayer1Turn) 1 else 2
        updateUI()
    }
    
    private fun startNewHand() {
        gameManager.startNewHand()
        deck.reset()
        isPlayer1Turn = true
        currentPlayerId = 1
        updateUI()
    }
    
    private fun resetGame() {
        gameManager.resetGame()
        gameManager.addPlayer("Игрок 1")
        gameManager.addPlayer("Игрок 2")
        deck.reset()
        isPlayer1Turn = true
        currentPlayerId = 1
        cardsContainer.removeAllViews()
        updateUI()
    }
    
    private fun showAllCards() {
        cardsContainer.removeAllViews()
        val allCards = deck.getCards()
        
        allCards.forEach { card ->
            val cardTextView = TextView(this).apply {
                text = card.toString()
                textSize = 12f
                setPadding(8, 4, 8, 4)
            }
            cardsContainer.addView(cardTextView)
        }
    }
    
    private fun updateUI() {
        updateCurrentPlayer()
        updatePlayerCards()
        updateTableCards()
        updateGamePhase()
        updatePot()
        updateRemainingCards()
    }
    
    private fun updateCurrentPlayer() {
        val playerName = if (isPlayer1Turn) "Игрок 1" else "Игрок 2"
        currentPlayerTextView.text = "Текущий игрок: $playerName"
    }
    
    private fun updatePlayerCards() {
        val currentPlayer = gameManager.getPlayerById(currentPlayerId)
        val cardsText = currentPlayer?.getCardsDisplay() ?: ""
        playerCardsTextView.text = "Ваши карты: $cardsText"
    }
    
    private fun updateTableCards() {
        val tableCardsText = gameManager.getTableCardsDisplay()
        tableCardsTextView.text = "Карты на столе: $tableCardsText"
    }
    
    private fun updateGamePhase() {
        val phase = gameManager.getGamePhase()
        val phaseText = when (phase) {
            GameManager.GamePhase.WAITING_FOR_PLAYERS -> "Ожидание игроков"
            GameManager.GamePhase.DEALING_CARDS -> "Раздача карт"
            GameManager.GamePhase.PREFLOP -> "Префлоп"
            GameManager.GamePhase.FLOP -> "Флоп"
            GameManager.GamePhase.TURN -> "Терн"
            GameManager.GamePhase.RIVER -> "Ривер"
            GameManager.GamePhase.SHOWDOWN -> "Шоудаун"
            GameManager.GamePhase.HAND_FINISHED -> "Раздача завершена"
        }
        gamePhaseTextView.text = "Фаза игры: $phaseText"
    }
    
    private fun updatePot() {
        potTextView.text = "Банк: ${gameManager.getPot()} фишек"
    }
    
    private fun updateRemainingCards() {
        remainingCardsTextView.text = "Осталось карт: ${deck.getRemainingCards()}"
    }
}