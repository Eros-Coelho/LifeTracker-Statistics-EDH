package com.md.assignment

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface GameDao {

    @Insert
    suspend fun insertGame(game: Game)

    @Query("SELECT * FROM Games ORDER BY date DESC")
    suspend fun getAllGames(): List<Game>
}