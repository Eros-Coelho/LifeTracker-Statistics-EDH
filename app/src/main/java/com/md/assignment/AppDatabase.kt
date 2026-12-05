package com.md.assignment

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [Player::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun playerDao() : PlayerDao
}