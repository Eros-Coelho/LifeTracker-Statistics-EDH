package com.md.assignment

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.md.assignment.ui.theme.Assignment_MDTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import android.view.Menu
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.room.Database
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.LaunchedEffect
import kotlin.collections.listOf
import kotlin.collections.emptyList

class Statistics : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {

            var totalGames by remember { mutableIntStateOf(0) } //variable to store total games played
            var playerWins by remember { mutableStateOf<Map<String, Int>>(emptyMap()) } //storing each player win
            var playedGames by remember { mutableStateOf<Map<String, Int>>(emptyMap()) } //storing games each player participated in
            var allPlayers by remember { mutableStateOf<List<Player>>(emptyList()) }
            var gameHistory by remember { mutableStateOf<List<Game>>(emptyList()) } //storing game history
            var averageRounds by remember { mutableStateOf<Double?>(null) } //storing average number of rounds

            LaunchedEffect(Unit) {
                try {
//                    getting access to game and player DAOs
                    val gameDao = DatabaseProvider
                        .getDatabase(this@Statistics)
                        .gameDao()

                    val playerDao = DatabaseProvider
                        .getDatabase(this@Statistics)
                        .playerDao()

                    allPlayers = playerDao.getAllPlayers() //retrieving all registered players

                    val games = gameDao.getAllGames() //retrieving all completed games

                    gameHistory = games //storing retrieved games to show on game history

//                    calculating average round count on every completed game
                    averageRounds = if (games.isNotEmpty()) {
                        games.map { it.rounds }.average()
                    } else {
                        null
                    }

//                    counting how many games each player participated in
                    playedGames = games
                        .flatMap { listOf(it.player1, it.player2, it.player3, it.player4) }
                        .groupingBy { it }
                        .eachCount()

                    totalGames = games.size //getting numnber of completed games as an int

//                    counting wins for each individual player
                    playerWins = games
                        .groupingBy { it.winner }
                        .eachCount()

//                    logging retrieved games for debugging
                    Log.d("Statistics", "Retrieved Games: $games")
                } catch (e: Exception) {
                    Log.e("Statistics", "Failed to retrieve games", e)
                }
            }

//            design choice same as main activity
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF000021))
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = 150.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Score Board",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text( //displaying total number of games played
                        text = "Total games played: $totalGames",
                        color = Color.White,
                        fontSize = 18.sp
                    )
                    Text( //displaying average number of turns a game has with this group
                        text = "Average number of turns per game: ${
                            averageRounds?.let {
                                "%.1f".format(
                                    it
                                )
                            } ?: "N/A"
                        }",
                        color = Color.White,
                        fontSize = 20.sp
                    )

//                    loop to show registered players in order of wins on leader board
                    allPlayers.sortedByDescending { playerWins[it.playerName] ?: 0 }
                        .forEach { player ->

                            val wins = playerWins[player.playerName] ?: 0
                            val gamesPlayed = playedGames[player.playerName] ?: 0

//                        calculating win rate based on games each player participated in
                            val winRate = if (gamesPlayed > 0) {
                                (wins.toFloat() / gamesPlayed) * 100
                            } else {
                                0f
                            }
                            val wonGames = gameHistory.filter { //filtering to get only the games each player has won
                                it.winner == player.playerName
                            }
                            val averageTurnCount = if (wonGames.isNotEmpty()) { //calculating average turns a player takes to win
                                wonGames.map { it.rounds }.average()
                            } else {
                                null
                            }
//                      showing leader board
                            Text(
                                text = "${player.playerName}: $wins: wins | $gamesPlayed games | ${
                                    averageTurnCount?.let {
                                        "%.1f".format(
                                            it
                                        )
                                    } ?: "N/A"
                                } turns | ${
                                    "%.1f".format(
                                        winRate
                                    )
                                }%",
                                color = Color.White,
                                fontSize = 20.sp
                            )
                        }

//                    loop to show 5 most recent games played
                    gameHistory.take(5).forEach { game ->
                        Text( //showing game number
                            text = "Game #${game.gameId}",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text( //showing participating players
                            text = "${game.player1}, ${game.player2}, ${game.player3}, ${game.player4}",
                            color = Color.White,
                            fontSize = 16.sp
                        )
                        Text( //showing winner
                            text = "Winner: ${game.winner} | Rounds: ${game.rounds}",
                            color = Color.White,
                            fontSize = 18.sp
                        )
                    }

//                    button to go back to main menu
                    Button(
                        onClick = {
                            val intent = Intent(this@Statistics, MainActivity::class.java)
                            startActivity(intent)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xff607d8b),
                            contentColor = Color(0xffffffff)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Back to Main Menu")
                    }
                }
            }
        }
    }
}