package com.example.cricketscorerpro.domain.usecase

import com.example.cricketscorerpro.data.local.entity.*
import com.example.cricketscorerpro.domain.engine.MatchEngine
import com.example.cricketscorerpro.domain.model.LiveMatchState
import com.example.cricketscorerpro.domain.repository.IMatchRepository
import com.example.cricketscorerpro.domain.repository.ITeamRepository
import kotlinx.coroutines.flow.Flow


class GetAllMatchesUseCase constructor(private val repo: IMatchRepository) {
    operator fun invoke(): Flow<List<MatchEntity>> = repo.getAllMatches()
}

class CreateMatchUseCase constructor(private val repo: IMatchRepository) {
    suspend operator fun invoke(match: MatchEntity): Long = repo.insertMatch(match)
}

class UpdateMatchUseCase constructor(private val repo: IMatchRepository) {
    suspend operator fun invoke(match: MatchEntity) = repo.updateMatch(match)
}

class DeleteMatchUseCase constructor(private val repo: IMatchRepository) {
    suspend operator fun invoke(match: MatchEntity) = repo.deleteMatch(match)
}

class CreateInningsUseCase constructor(private val repo: IMatchRepository) {
    suspend operator fun invoke(innings: InningsEntity): Long = repo.insertInnings(innings)
}

/**
 * Records a new ball event and returns the updated LiveMatchState.
 * Also handles auto-recalculation via MatchEngine.
 */
class RecordBallUseCase constructor(
    private val repo: IMatchRepository,
    private val engine: MatchEngine
) {
    suspend operator fun invoke(event: BallEventEntity): LiveMatchState? {
        repo.insertBallEvent(event)
        return engine.buildLiveState(event.inningsId)
    }
}

/**
 * Edits an existing ball event and replays the entire innings to recalculate state.
 * This is the Score Correction use case.
 */
class EditBallEventUseCase constructor(
    private val repo: IMatchRepository,
    private val engine: MatchEngine
) {
    suspend operator fun invoke(event: BallEventEntity): LiveMatchState? {
        repo.updateBallEvent(event)
        return engine.buildLiveState(event.inningsId)
    }
}

/**
 * Deletes a ball event and replays the entire innings.
 * Handles edge cases like deleting a wicket (dismissed batsman restored).
 */
class DeleteBallEventUseCase constructor(
    private val repo: IMatchRepository,
    private val engine: MatchEngine
) {
    suspend operator fun invoke(eventId: Long, inningsId: Long): LiveMatchState? {
        repo.deleteBallEvent(eventId)
        return engine.buildLiveState(inningsId)
    }
}

class GetLiveMatchStateUseCase constructor(
    private val engine: MatchEngine
) {
    suspend operator fun invoke(inningsId: Long): LiveMatchState? =
        engine.buildLiveState(inningsId)
}

class GetMatchWithDetailsUseCase constructor(
    private val matchRepo: IMatchRepository,
    private val teamRepo: ITeamRepository
) {
    suspend operator fun invoke(matchId: Long): MatchDetails? {
        val match = matchRepo.getMatchById(matchId) ?: return null
        val teamA = teamRepo.getTeamById(match.teamAId) ?: return null
        val teamB = teamRepo.getTeamById(match.teamBId) ?: return null
        val innings = matchRepo.getInningsForMatchOnce(matchId)
        return MatchDetails(match, teamA, teamB, innings)
    }
}

data class MatchDetails(
    val match: MatchEntity,
    val teamA: TeamEntity,
    val teamB: TeamEntity,
    val innings: List<InningsEntity>
)
