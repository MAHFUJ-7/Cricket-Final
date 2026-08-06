package com.example.cricketscorerpro.domain.engine

import com.example.cricketscorerpro.data.local.entity.*
import com.example.cricketscorerpro.domain.model.*
import com.example.cricketscorerpro.domain.repository.IMatchRepository
import com.example.cricketscorerpro.domain.repository.ITeamRepository



/**
 * MatchEngine is the core business logic component.
 * It rebuilds [LiveMatchState] by replaying all [BallEventEntity] records from scratch.
 * This ensures score correction (edit/delete) is always consistent.
 */

class MatchEngine constructor(
    private val matchRepo: IMatchRepository,
    private val teamRepo: ITeamRepository
) {

    // ─────────────────────────────────────────────────────────────────────
    //  Public API
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Builds the complete [LiveMatchState] for an innings by replaying every
     * recorded delivery in sequence. Call this after any mutation (add/edit/delete).
     */
    suspend fun buildLiveState(inningsId: Long): LiveMatchState? {
        val innings = matchRepo.getInningsById(inningsId) ?: return null
        val match = matchRepo.getMatchById(innings.matchId) ?: return null
        val events = matchRepo.getBallEventsForInningsOnce(inningsId)

        val battingTeamEntity = teamRepo.getTeamById(innings.battingTeamId) ?: return null
        val bowlingTeamEntity = teamRepo.getTeamById(innings.bowlingTeamId) ?: return null
        val battingPlayers = teamRepo.getPlayersForTeamOnce(innings.battingTeamId)
        val bowlingPlayers = teamRepo.getPlayersForTeamOnce(innings.bowlingTeamId)

        val playerMap: Map<Long, Player> = (battingPlayers + bowlingPlayers).associate { p ->
            p.id to p.toDomain()
        }

        return replayEvents(
            events = events,
            innings = innings,
            match = match,
            battingTeam = battingTeamEntity.toDomain(battingPlayers.map { it.toDomain() }),
            bowlingTeam = bowlingTeamEntity.toDomain(bowlingPlayers.map { it.toDomain() }),
            playerMap = playerMap
        )
    }

    /**
     * Computes what the next ball's context should be:
     * current striker, non-striker, bowler, over number, ball number.
     * Used by the UI before inserting a new BallEvent.
     */
    suspend fun getNextBallContext(inningsId: Long): NextBallContext? {
        val state = buildLiveState(inningsId) ?: return null
        return NextBallContext(
            striker = state.striker,
            nonStriker = state.nonStriker,
            bowler = state.currentBowler,
            overNumber = state.overNumber,
            ballInOver = state.ballInOver,
            sequenceNumber = state.ballHistory.size
        )
    }

    // ─────────────────────────────────────────────────────────────────────
    //  Core Replay Engine
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Replays [events] sequentially, building up all aggregate statistics.
     * This is the heart of the score correction system.
     */
    private fun replayEvents(
        events: List<BallEventEntity>,
        innings: InningsEntity,
        match: MatchEntity,
        battingTeam: Team,
        bowlingTeam: Team,
        playerMap: Map<Long, Player>
    ): LiveMatchState {
        // ── Initial state from innings setup ──────────────────────────
        var strikerId = innings.openingStrikerId
        var nonStrikerId = innings.openingNonStrikerId
        var currentBowlerId = innings.openingBowlerId

        var totalRuns = 0
        var wickets = 0
        var legalBalls = 0
        var extrasWides = 0
        var extrasNoBalls = 0
        var extrasByes = 0
        var extrasLegByes = 0

        // Tracking which batsmen are active/dismissed
        // battingOrder: list of player IDs in batting order (opener first)
        val battingOrder = mutableListOf(innings.openingStrikerId, innings.openingNonStrikerId)
        val dismissedBatsmen = mutableSetOf<Long>()

        // Per-player stats maps
        val batterRuns = mutableMapOf<Long, Int>().withDefault { 0 }
        val batterBalls = mutableMapOf<Long, Int>().withDefault { 0 }
        val batterFours = mutableMapOf<Long, Int>().withDefault { 0 }
        val batterSixes = mutableMapOf<Long, Int>().withDefault { 0 }
        val batterDismissed = mutableMapOf<Long, DismissalType?>()
        val batterDismissedBy = mutableMapOf<Long, Long?>()

        val bowlerBalls = mutableMapOf<Long, Int>().withDefault { 0 }
        val bowlerRuns = mutableMapOf<Long, Int>().withDefault { 0 }
        val bowlerWickets = mutableMapOf<Long, Int>().withDefault { 0 }
        val bowlerWides = mutableMapOf<Long, Int>().withDefault { 0 }
        val bowlerNoBalls = mutableMapOf<Long, Int>().withDefault { 0 }

        // Partnership tracking
        var partnershipRuns = 0
        var partnershipBalls = 0

        // Fall of wickets
        val fallOfWickets = mutableListOf<FallOfWicket>()

        // Ball history
        val ballHistory = mutableListOf<BallEvent>()

        // Bowler maiden tracking: runs per over per bowler
        // key = bowlerId, value = list of (over_number -> runs_in_that_over)
        val bowlerOverRuns = mutableMapOf<Long, MutableMap<Int, Int>>()

        // ── Replay each delivery ──────────────────────────────────────
        for (event in events) {
            val bowlerId = event.bowlerId
            currentBowlerId = bowlerId

            val runsOnBat = event.runsScored
            val extrasRuns = event.extrasRuns
            val totalOnBall = runsOnBat + extrasRuns
            val isLegal = event.isLegalBall

            // Update totals
            totalRuns += totalOnBall

            // Update extras breakdown
            when (event.extrasType) {
                "WIDE" -> {
                    extrasWides += extrasRuns
                    bowlerWides[bowlerId] = (bowlerWides[bowlerId] ?: 0) + extrasRuns
                }
                "NO_BALL" -> {
                    extrasNoBalls += 1
                    bowlerNoBalls[bowlerId] = (bowlerNoBalls[bowlerId] ?: 0) + 1
                }
                "BYE" -> extrasByes += extrasRuns
                "LEG_BYE" -> extrasLegByes += extrasRuns
                else -> Unit
            }

            // Update bowler runs conceded (wides & no-balls count against bowler)
            val bowlerRunsOnBall = when (event.extrasType) {
                "BYE", "LEG_BYE" -> 0 // byes not charged to bowler
                else -> totalOnBall
            }
            bowlerRuns[bowlerId] = (bowlerRuns[bowlerId] ?: 0) + bowlerRunsOnBall

            // Track runs per over for maiden calculation
            val overKey = event.overNumber
            val bowlerOverMap = bowlerOverRuns.getOrPut(bowlerId) { mutableMapOf() }
            bowlerOverMap[overKey] = (bowlerOverMap[overKey] ?: 0) + bowlerRunsOnBall

            // Legal ball: update ball counts
            if (isLegal) {
                legalBalls++
                bowlerBalls[bowlerId] = (bowlerBalls[bowlerId] ?: 0) + 1
                partnershipBalls++

                // Batsman balls faced (only on legal delivery, not wide)
                if (event.extrasType != "WIDE") {
                    val bid = event.batsmanId
                    batterBalls[bid] = (batterBalls[bid] ?: 0) + 1
                }
            }

            // Runs scored off bat by batsman
            if (event.extrasType == null || event.extrasType == "NO_BALL") {
                // Runs off bat credited to batsman
                val bid = event.batsmanId
                batterRuns[bid] = (batterRuns[bid] ?: 0) + runsOnBat
                partnershipRuns += runsOnBat
                if (runsOnBat == 4) batterFours[bid] = (batterFours[bid] ?: 0) + 1
                if (runsOnBat == 6) batterSixes[bid] = (batterSixes[bid] ?: 0) + 1
            } else {
                // Bye/LegBye - not off bat
                partnershipRuns += extrasRuns
            }

            // Wicket processing
            if (event.isWicket) {
                val outId = event.outBatsmanId ?: event.batsmanId
                wickets++
                bowlerWickets[bowlerId] = (bowlerWickets[bowlerId] ?: 0) + 1
                batterDismissed[outId] = event.dismissalType?.let {
                    runCatching { DismissalType.valueOf(it) }.getOrNull()
                }
                batterDismissedBy[outId] = bowlerId
                dismissedBatsmen.add(outId)

                // Fall of wicket record
                fallOfWickets.add(
                    FallOfWicket(
                        wicketNumber = wickets,
                        runs = totalRuns,
                        overs = "${event.overNumber}.${event.ballInOver + 1}",
                        player = playerMap[outId] ?: Player(outId, 0, "Unknown", PlayerRole.BATSMAN)
                    )
                )

                // Bring in new batsman
                val newBatsmanId = event.newBatsmanId
                if (newBatsmanId != null && newBatsmanId !in battingOrder) {
                    battingOrder.add(newBatsmanId)
                }

                // Update striker/non-striker after wicket
                if (outId == strikerId) {
                    strikerId = newBatsmanId ?: findNextBatsman(battingOrder, dismissedBatsmen, strikerId, nonStrikerId)
                } else if (outId == nonStrikerId) {
                    nonStrikerId = newBatsmanId ?: findNextBatsman(battingOrder, dismissedBatsmen, strikerId, nonStrikerId)
                }

                // Reset partnership
                partnershipRuns = 0
                partnershipBalls = 0
            }

            // Strike rotation after legal ball
            // Rotate if: odd runs off bat OR end of over (handled separately)
            if (isLegal) {
                val totalBatRuns = if (event.extrasType == null || event.extrasType == "NO_BALL") runsOnBat else 0
                val shouldRotate = totalBatRuns % 2 == 1
                val isEndOfOver = (legalBalls % 6 == 0)

                if (shouldRotate) {
                    val temp = strikerId
                    strikerId = nonStrikerId
                    nonStrikerId = temp
                }
                if (isEndOfOver) {
                    val temp = strikerId
                    strikerId = nonStrikerId
                    nonStrikerId = temp
                }
            }

            // Build ball event for history
            ballHistory.add(
                BallEvent(
                    id = event.id,
                    inningsId = event.inningsId,
                    sequenceNumber = event.sequenceNumber,
                    overNumber = event.overNumber,
                    ballInOver = event.ballInOver,
                    batsman = playerMap[event.batsmanId] ?: Player(event.batsmanId, 0, "?", PlayerRole.BATSMAN),
                    nonStriker = playerMap[event.nonStrikerId] ?: Player(event.nonStrikerId, 0, "?", PlayerRole.BATSMAN),
                    bowler = playerMap[event.bowlerId] ?: Player(event.bowlerId, 0, "?", PlayerRole.BOWLER),
                    runsScored = event.runsScored,
                    extrasType = event.extrasType?.let { runCatching { ExtrasType.valueOf(it) }.getOrNull() },
                    extrasRuns = event.extrasRuns,
                    isWicket = event.isWicket,
                    dismissalType = event.dismissalType?.let { runCatching { DismissalType.valueOf(it) }.getOrNull() },
                    outBatsman = event.outBatsmanId?.let { playerMap[it] },
                    newBatsman = event.newBatsmanId?.let { playerMap[it] },
                    isLegalBall = event.isLegalBall
                )
            )
        }

        // ── Compute maiden overs ──────────────────────────────────────
        val bowlerMaidens = mutableMapOf<Long, Int>().withDefault { 0 }
        for ((bowlerId, overMap) in bowlerOverRuns) {
            val maidens = overMap.values.count { it == 0 }
            bowlerMaidens[bowlerId] = maidens
        }

        // ── Assemble BatterStats ──────────────────────────────────────
        val batterStatsMap = battingOrder.associateWith { pid ->
            val player = playerMap[pid] ?: Player(pid, 0, "Unknown", PlayerRole.BATSMAN)
            BatterStats(
                player = player,
                runsScored = batterRuns.getValue(pid),
                ballsFaced = batterBalls.getValue(pid),
                fours = batterFours.getValue(pid),
                sixes = batterSixes.getValue(pid),
                isDismissed = pid in dismissedBatsmen,
                dismissalType = batterDismissed[pid],
                dismissedBy = batterDismissedBy[pid]?.let { playerMap[it] }
            )
        }

        // ── Assemble BowlerStats ──────────────────────────────────────
        val bowlerStatsMap = bowlerBalls.keys.associateWith { pid ->
            val player = playerMap[pid] ?: Player(pid, 0, "Unknown", PlayerRole.BOWLER)
            BowlerStats(
                player = player,
                ballsBowled = bowlerBalls.getValue(pid),
                runsConceded = bowlerRuns.getValue(pid),
                wicketsTaken = bowlerWickets.getValue(pid),
                maidens = bowlerMaidens.getValue(pid),
                widesBowled = bowlerWides.getValue(pid),
                noBallsBowled = bowlerNoBalls.getValue(pid)
            )
        }

        val isComplete = wickets >= 10 || legalBalls >= innings.totalOvers().let { if (it > 0) it else match.totalOvers } * 6

        return LiveMatchState(
            matchId = innings.matchId,
            inningsId = innings.id,
            inningsNumber = innings.inningsNumber,
            battingTeam = battingTeam,
            bowlingTeam = bowlingTeam,
            totalRuns = totalRuns,
            wickets = wickets,
            legalBalls = legalBalls,
            totalOvers = match.totalOvers,
            extras = ExtrasBreakdown(extrasWides, extrasNoBalls, extrasByes, extrasLegByes),
            striker = playerMap[strikerId],
            nonStriker = playerMap[nonStrikerId],
            currentBowler = playerMap[currentBowlerId],
            batterStats = batterStatsMap,
            bowlerStats = bowlerStatsMap,
            currentPartnership = if (strikerId != 0L && nonStrikerId != 0L) {
                val s = playerMap[strikerId]
                val ns = playerMap[nonStrikerId]
                if (s != null && ns != null) Partnership(s, ns, partnershipRuns, partnershipBalls) else null
            } else null,
            fallOfWickets = fallOfWickets,
            ballHistory = ballHistory,
            targetRuns = innings.targetRuns,
            isInningsComplete = isComplete
        )
    }

    // ─────────────────────────────────────────────────────────────────────
    //  Helpers
    // ─────────────────────────────────────────────────────────────────────

    private fun findNextBatsman(
        order: List<Long>,
        dismissed: Set<Long>,
        strikerId: Long,
        nonStrikerId: Long
    ): Long {
        return order.firstOrNull { it !in dismissed && it != strikerId && it != nonStrikerId } ?: 0L
    }

    // Extension helpers
    private fun com.example.cricketscorerpro.data.local.entity.TeamEntity.toDomain(players: List<Player> = emptyList()) =
        Team(id = id, name = name, logoColor = logoColor.toLong(), players = players)

    private fun com.example.cricketscorerpro.data.local.entity.PlayerEntity.toDomain() =
        Player(
            id = id,
            teamId = teamId,
            name = name,
            role = runCatching { PlayerRole.valueOf(role) }.getOrDefault(PlayerRole.BATSMAN),
            jerseyNumber = jerseyNumber
        )

    private fun InningsEntity.totalOvers(): Int = 0 // placeholder; match totalOvers used above
}

data class NextBallContext(
    val striker: Player?,
    val nonStriker: Player?,
    val bowler: Player?,
    val overNumber: Int,
    val ballInOver: Int,
    val sequenceNumber: Int
)
