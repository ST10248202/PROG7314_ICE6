package com.example.xando

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.GridLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.*

class OnlineActivity : AppCompatActivity() {

    private lateinit var db: DatabaseReference
    private var roomId: String = ""
    private var playerName: String = ""
    private var isPlayerX = true
    private lateinit var statusText: TextView
    private lateinit var grid: GridLayout
    private var board = Array(9) { "" }
    private var currentTurn = "X"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_online)

        db = FirebaseDatabase.getInstance().reference

        val nameInput = findViewById<EditText>(R.id.nameInput)
        val roomInput = findViewById<EditText>(R.id.roomInput)
        val joinBtn = findViewById<Button>(R.id.joinBtn)
        statusText = findViewById(R.id.statusText)
        grid = findViewById(R.id.gridLayout)

        // Join/create a room
        joinBtn.setOnClickListener {
            playerName = nameInput.text.toString().ifEmpty { "Player" }
            roomId = roomInput.text.toString().ifEmpty { "defaultRoom" }
            setupGameRoom()
        }
    }

    private fun setupGameRoom() {
        val gameRef = db.child("games").child(roomId)

        gameRef.child("player1").get().addOnSuccessListener {
            if (it.value == null) {
                isPlayerX = true
                gameRef.child("player1").setValue(playerName)
            } else {
                isPlayerX = false
                gameRef.child("player2").setValue(playerName)
            }
            listenForUpdates()
        }
    }

    private fun listenForUpdates() {
        val gameRef = db.child("games").child(roomId)

        gameRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val boardList = snapshot.child("board").children.map { it.value?.toString() ?: "" }
                if (boardList.size == 9) {
                    board = boardList.toTypedArray()
                    updateBoardUI()
                }
                currentTurn = snapshot.child("turn").getValue(String::class.java) ?: "X"
                val winner = snapshot.child("winner").getValue(String::class.java) ?: ""
                if (winner.isNotEmpty()) statusText.text = "Winner: $winner"
            }

            override fun onCancelled(error: DatabaseError) {}
        })

        setupBoardClickListeners(gameRef)
    }

    private fun setupBoardClickListeners(gameRef: DatabaseReference) {
        for (i in 0 until grid.childCount) {
            val cell = grid.getChildAt(i) as Button
            cell.setOnClickListener {
                if (board[i].isEmpty() && ((isPlayerX && currentTurn == "X") || (!isPlayerX && currentTurn == "O"))) {
                    board[i] = if (isPlayerX) "X" else "O"
                    currentTurn = if (currentTurn == "X") "O" else "X"

                    gameRef.child("board").setValue(board.toList())
                    gameRef.child("turn").setValue(currentTurn)

                    val winner = checkWinner()
                    if (winner.isNotEmpty()) {
                        gameRef.child("winner").setValue(winner)
                    }
                }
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
            if (board[line[0]] == board[line[1]] && board[line[1]] == board[line[2]] && board[line[0]].isNotEmpty()) {
                return board[line[0]]
            }
        }
        return ""
        updateLeaderboard(checkWinner())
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
