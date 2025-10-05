package com.example.xando

import android.os.Bundle
import android.widget.Button
import android.widget.GridLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase
import kotlin.math.max
import kotlin.math.min

class SoloActivity : AppCompatActivity() {

    private lateinit var grid: GridLayout
    private lateinit var statusText: TextView
    private var board = Array(9) { "" }
    private var gameOver = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_solo)

        grid = findViewById(R.id.gridLayout)
        statusText = findViewById(R.id.statusText)

        setupBoardClickListeners()
    }

    private fun setupBoardClickListeners() {
        for (i in 0 until grid.childCount) {
            val cell = grid.getChildAt(i) as Button
            val index = i
            cell.setOnClickListener {
                if (board[index].isEmpty() && !gameOver) {
                    board[index] = "X"
                    updateBoardUI()
                    val winner = checkWinner()
                    if (winner.isNotEmpty()) {
                        statusText.text = "Winner: $winner"
                        gameOver = true
                    } else {
                        aiMove()
                    }
                }
            }
        }
    }

    private fun aiMove() {
        val bestMove = findBestMove()
        if (bestMove != -1) {
            board[bestMove] = "O"
            updateBoardUI()
            val winner = checkWinner()
            if (winner.isNotEmpty()) {
                statusText.text = "Winner: $winner"
                gameOver = true
            }
        }
    }

    private fun updateBoardUI() {
        for (i in 0 until grid.childCount) {
            val cell = grid.getChildAt(i) as Button
            cell.text = board[i]
        }
    }

    private fun checkWinner(): String {
        val wins = arrayOf(
            intArrayOf(0, 1, 2), intArrayOf(3, 4, 5), intArrayOf(6, 7, 8),
            intArrayOf(0, 3, 6), intArrayOf(1, 4, 7), intArrayOf(2, 5, 8),
            intArrayOf(0, 4, 8), intArrayOf(2, 4, 6)
        )
        for (line in wins) {
            if (board[line[0]] == board[line[1]] &&
                board[line[1]] == board[line[2]] &&
                board[line[0]].isNotEmpty()
            ) {
                return board[line[0]]
            }
        }
        return if (board.none { it.isEmpty() }) "Draw" else ""
        updateLeaderboard(checkWinner())
    }

    // ----- Minimax AI -----
    private fun minimax(depth: Int, isMax: Boolean): Int {
        val winner = checkWinner()
        if (winner == "X") return -10 + depth
        if (winner == "O") return 10 - depth
        if (winner == "Draw") return 0

        if (isMax) {
            var best = Int.MIN_VALUE
            for (i in board.indices) {
                if (board[i].isEmpty()) {
                    board[i] = "O"
                    best = max(best, minimax(depth + 1, false))
                    board[i] = ""
                }
            }
            return best
        } else {
            var best = Int.MAX_VALUE
            for (i in board.indices) {
                if (board[i].isEmpty()) {
                    board[i] = "X"
                    best = min(best, minimax(depth + 1, true))
                    board[i] = ""
                }
            }
            return best
        }
    }

    private fun findBestMove(): Int {
        var bestVal = Int.MIN_VALUE
        var bestMove = -1
        for (i in board.indices) {
            if (board[i].isEmpty()) {
                board[i] = "O"
                val moveVal = minimax(0, false)
                board[i] = ""
                if (moveVal > bestVal) {
                    bestMove = i
                    bestVal = moveVal
                }
            }
        }
        return bestMove
    }

    private fun updateLeaderboard(winner: String) {
        if (winner == "Draw") return
        val leaderboardRef = FirebaseDatabase.getInstance().reference.child("leaderboard")
        leaderboardRef.child(winner).get().addOnSuccessListener {
            val currentScore = it.value?.toString()?.toIntOrNull() ?: 0
            leaderboardRef.child(winner).setValue(currentScore + 1)
        }
    }

}
