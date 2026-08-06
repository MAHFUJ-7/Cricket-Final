package com.example.cricketscorerpro.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.cricketscorerpro.data.local.dao.MatchDao
import com.example.cricketscorerpro.data.local.dao.TeamDao
import com.example.cricketscorerpro.data.local.entity.*

@Database(
    entities = [
        TeamEntity::class,
        PlayerEntity::class,
        MatchEntity::class,
        InningsEntity::class,
        BallEventEntity::class,
        PlayerStatsEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class CricketDatabase : RoomDatabase() {
    abstract fun teamDao(): TeamDao
    abstract fun matchDao(): MatchDao

    companion object {
        const val DATABASE_NAME = "cricket_scorer_pro.db"
    }
}
