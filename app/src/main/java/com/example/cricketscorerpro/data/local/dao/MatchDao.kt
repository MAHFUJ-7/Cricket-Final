package com.example.cricketscorerpro.data.local.dao

import androidx.room.*
import com.example.cricketscorerpro.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchDao {
    @Query("SELECT * FROM matches ORDER BY createdAt DESC")
    fun getAllMatches(): Flow<List<MatchEntity>>

    @Query("SELECT * FROM matches WHERE id = :id")
    suspend fun getMatchById(id: Long): MatchEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatch(match: MatchEntity): Long

    @Update
    suspend fun updateMatch(match: MatchEntity)

    @Delete
    suspend fun deleteMatch(match: MatchEntity)

    @Query("SELECT * FROM innings WHERE matchId = :matchId ORDER BY inningsNumber ASC")
    fun getInningsForMatch(matchId: Long): Flow<List<InningsEntity>>

    @Query("SELECT * FROM innings WHERE matchId = :matchId ORDER BY inningsNumber ASC")
    suspend fun getInningsForMatchOnce(matchId: Long): List<InningsEntity>

    @Query("SELECT * FROM innings WHERE id = :inningsId")
    suspend fun getInningsById(inningsId: Long): InningsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInnings(innings: InningsEntity): Long

    @Update
    suspend fun updateInnings(innings: InningsEntity)

    @Query("SELECT * FROM ball_events WHERE inningsId = :inningsId ORDER BY sequenceNumber ASC")
    fun getBallEventsForInnings(inningsId: Long): Flow<List<BallEventEntity>>

    @Query("SELECT * FROM ball_events WHERE inningsId = :inningsId ORDER BY sequenceNumber ASC")
    suspend fun getBallEventsForInningsOnce(inningsId: Long): List<BallEventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBallEvent(event: BallEventEntity): Long

    @Update
    suspend fun updateBallEvent(event: BallEventEntity)

    @Query("DELETE FROM ball_events WHERE id = :id")
    suspend fun deleteBallEvent(id: Long)

    @Query("SELECT * FROM player_stats WHERE inningsId = :inningsId")
    suspend fun getPlayerStatsForInnings(inningsId: Long): List<PlayerStatsEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlayerStats(stats: PlayerStatsEntity): Long

    @Query("DELETE FROM player_stats WHERE inningsId = :inningsId")
    suspend fun deletePlayerStatsForInnings(inningsId: Long)

    @Query("SELECT * FROM matches WHERE status != 'COMPLETED' ORDER BY createdAt DESC LIMIT 1")
    suspend fun getActiveMatch(): MatchEntity?
}
