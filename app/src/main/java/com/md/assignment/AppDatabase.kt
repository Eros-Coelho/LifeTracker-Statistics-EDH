package com.md.assignment

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [Player::class, Game::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun playerDao() : PlayerDao

    abstract fun gameDao() : GameDao
}