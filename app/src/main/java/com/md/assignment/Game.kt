package com.md.assignment

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "Games")
data class Game(
    @PrimaryKey(autoGenerate = true) //auto generating primary keys for games

//    vals for game ID, player names, the winner, number of rounds, and date when the game happened
    val gameId: Int = 0,
    val player1: String,
    val player2: String,
    val player3: String,
    val player4: String,

    val winner: String,
    val rounds: Int,

    val date: Long = System.currentTimeMillis()
)