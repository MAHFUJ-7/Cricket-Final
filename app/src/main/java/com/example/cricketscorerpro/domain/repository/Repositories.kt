package com.example.cricketscorerpro.domain.repository

import com.example.cricketscorerpro.data.local.entity.*
import com.example.cricketscorerpro.domain.model.*
import kotlinx.coroutines.flow.Flow

interface ITeamRepository {
    fun getAllTeams(): Flow<List<TeamEntity>>
    suspend fun getTeamById(id: Long): TeamEntity?
    suspend fun insertTeam(team: TeamEntity): Long
    suspend fun updateTeam(team: TeamEntity)
    suspend fun deleteTeam(team: TeamEntity)
    fun getPlayersForTeam(teamId: Long): Flow<List<PlayerEntity>>
    suspend fun getPlayersForTeamOnce(teamId: Long): List<PlayerEntity>
    suspend fun getPlayerById(id: Long): PlayerEntity?
    suspend fun insertPlayer(player: PlayerEntity): Long
    suspend fun updatePlayer(player: PlayerEntity)
    suspend fun deletePlayer(player: PlayerEntity)
    suspend fun getPlayersByIds(ids: List<Long>): List<PlayerEntity>
}

interface IMatchRepository {
    fun getAllMatches(): Flow<List<MatchEntity>>
    suspend fun getMatchById(id: Long): MatchEntity?
    suspend fun insertMatch(match: MatchEntity): Long
    suspend fun updateMatch(match: MatchEntity)
    suspend fun deleteMatch(match: MatchEntity)
    suspend fun getActiveMatch(): MatchEntity?
    fun getInningsForMatch(matchId: Long): Flow<List<InningsEntity>>
    suspend fun getInningsForMatchOnce(matchId: Long): List<InningsEntity>
    suspend fun getInningsById(inningsId: Long): InningsEntity?
    suspend fun insertInnings(innings: InningsEntity): Long
    suspend fun updateInnings(innings: InningsEntity)
    fun getBallEventsForInnings(inningsId: Long): Flow<List<BallEventEntity>>
    suspend fun getBallEventsForInningsOnce(inningsId: Long): List<BallEventEntity>
    suspend fun insertBallEvent(event: BallEventEntity): Long
    suspend fun updateBallEvent(event: BallEventEntity)
    suspend fun deleteBallEvent(id: Long)
    suspend fun getPlayerStatsForInnings(inningsId: Long): List<PlayerStatsEntity>
    suspend fun insertPlayerStats(stats: PlayerStatsEntity): Long
    suspend fun deletePlayerStatsForInnings(inningsId: Long)
}
