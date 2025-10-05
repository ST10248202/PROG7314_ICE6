package com.example.xando

import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.*

class LeaderboardActivity : AppCompatActivity() {

    private lateinit var leaderboardLayout: LinearLayout
    private lateinit var db: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_leaderboard)

        leaderboardLayout = findViewById(R.id.leaderboardLayout)
        db = FirebaseDatabase.getInstance().reference.child("leaderboard")

        loadLeaderboard()
    }

    private fun loadLeaderboard() {
        db.orderByValue().limitToLast(10) // top 10
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    leaderboardLayout.removeAllViews()

                    val scores = mutableListOf<Pair<String, Int>>()
                    for (child in snapshot.children) {
                        val name = child.key ?: ""
                        val score = child.value.toString().toIntOrNull() ?: 0
                        scores.add(name to score)
                    }
                    // Sort descending
                    scores.sortByDescending { it.second }

                    for ((name, score) in scores) {
                        val tv = TextView(this@LeaderboardActivity)
                        tv.text = "$name - $score wins"
                        tv.textSize = 18f
                        leaderboardLayout.addView(tv)
                    }
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }
}
