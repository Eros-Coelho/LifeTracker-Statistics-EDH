package com.md.assignment

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

@Dao
interface PlayerDao {

    @Insert
    suspend fun insertPlayer(player:Player)

    @Query("SELECT * FROM players ORDER BY playerName ASC")
    suspend fun getAllPlayers(): List<Player>

    @Delete
    suspend fun deletePlayer(player:Player)
}