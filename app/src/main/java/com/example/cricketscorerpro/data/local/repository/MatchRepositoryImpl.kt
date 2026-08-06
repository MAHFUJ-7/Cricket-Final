package com.example.cricketscorerpro.data.local.repository

import com.example.cricketscorerpro.data.local.dao.MatchDao
import com.example.cricketscorerpro.data.local.entity.*
import com.example.cricketscorerpro.domain.repository.IMatchRepository
import kotlinx.coroutines.flow.Flow


class MatchRepositoryImpl constructor(
    private val matchDao: MatchDao
) : IMatchRepository {
    override fun getAllMatches(): Flow<List<MatchEntity>> = matchDao.getAllMatches()
    override suspend fun getMatchById(id: Long): MatchEntity? = matchDao.getMatchById(id)
    override suspend fun insertMatch(match: MatchEntity): Long = matchDao.insertMatch(match)
    override suspend fun updateMatch(match: MatchEntity) = matchDao.updateMatch(match)
    override suspend fun deleteMatch(match: MatchEntity) = matchDao.deleteMatch(match)
    override suspend fun getActiveMatch(): MatchEntity? = matchDao.getActiveMatch()
    override fun getInningsForMatch(matchId: Long): Flow<List<InningsEntity>> = matchDao.getInningsForMatch(matchId)
    override suspend fun getInningsForMatchOnce(matchId: Long): List<InningsEntity> = matchDao.getInningsForMatchOnce(matchId)
    override suspend fun getInningsById(inningsId: Long): InningsEntity? = matchDao.getInningsById(inningsId)
    override suspend fun insertInnings(innings: InningsEntity): Long = matchDao.insertInnings(innings)
    override suspend fun updateInnings(innings: InningsEntity) = matchDao.updateInnings(innings)
    override fun getBallEventsForInnings(inningsId: Long): Flow<List<BallEventEntity>> = matchDao.getBallEventsForInnings(inningsId)
    override suspend fun getBallEventsForInningsOnce(inningsId: Long): List<BallEventEntity> = matchDao.getBallEventsForInningsOnce(inningsId)
    override suspend fun insertBallEvent(event: BallEventEntity): Long = matchDao.insertBallEvent(event)
    override suspend fun updateBallEvent(event: BallEventEntity) = matchDao.updateBallEvent(event)
    override suspend fun deleteBallEvent(id: Long) = matchDao.deleteBallEvent(id)
    override suspend fun getPlayerStatsForInnings(inningsId: Long): List<PlayerStatsEntity> = matchDao.getPlayerStatsForInnings(inningsId)
    override suspend fun insertPlayerStats(stats: PlayerStatsEntity): Long = matchDao.insertPlayerStats(stats)
    override suspend fun deletePlayerStatsForInnings(inningsId: Long) = matchDao.deletePlayerStatsForInnings(inningsId)
}
