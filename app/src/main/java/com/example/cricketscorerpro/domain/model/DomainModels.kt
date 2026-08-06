package com.example.cricketscorerpro.domain.model

import com.example.cricketscorerpro.data.local.entity.*

// ─── Enums ───────────────────────────────────

enum class PlayerRole { BATSMAN, BOWLER, ALL_ROUNDER, WICKET_KEEPER }

enum class ExtrasType { WIDE, NO_BALL, BYE, LEG_BYE }

enum class DismissalType { CAUGHT, BOWLED, LBW, RUN_OUT, STUMPED, HIT_WICKET }

enum class TossDecision { BAT, BOWL }

enum class MatchStatus { SETUP, FIRST_INNINGS, SECOND_INNINGS, COMPLETED }

// ─── Domain Models ───────────────────────────

data class Team(
    val id: Long = 0,
    val name: String,
    val logoColor: Long = 0xFF2E7D32L,
    val players: List<Player> = emptyList()
)

data class Player(
    val id: Long = 0,
    val teamId: Long,
    val name: String,
    val role: PlayerRole,
    val jerseyNumber: Int = 0
)

data class BatterStats(
    val player: Player,
    val runsScored: Int = 0,
    val ballsFaced: Int = 0,
    val fours: Int = 0,
    val sixes: Int = 0,
    val isDismissed: Boolean = false,
    val dismissalType: DismissalType? = null,
    val dismissedBy: Player? = null
) {
    val strikeRate: Double get() = if (ballsFaced == 0) 0.0 else (runsScored * 100.0 / ballsFaced)
}

data class BowlerStats(
    val player: Player,
    val ballsBowled: Int = 0,
    val runsConceded: Int = 0,
    val wicketsTaken: Int = 0,
    val maidens: Int = 0,
    val widesBowled: Int = 0,
    val noBallsBowled: Int = 0
) {
    val oversText: String get() {
        val overs = ballsBowled / 6
        val balls = ballsBowled % 6
        return "$overs.$balls"
    }
    val economyRate: Double get() {
        val overs = ballsBowled / 6.0
        return if (overs == 0.0) 0.0 else runsConceded / overs
    }
}

data class Partnership(
    val batsman1: Player,
    val batsman2: Player,
    val runs: Int = 0,
    val balls: Int = 0
)

data class FallOfWicket(
    val wicketNumber: Int,
    val runs: Int,
    val overs: String,
    val player: Player
)

data class ExtrasBreakdown(
    val wides: Int = 0,
    val noBalls: Int = 0,
    val byes: Int = 0,
    val legByes: Int = 0
) {
    val total: Int get() = wides + noBalls + byes + legByes
}

/**
 * The single source of truth for the live scoring UI.
 * Rebuilt by MatchEngine every time a ball is recorded or corrected.
 */
data class LiveMatchState(
    val matchId: Long,
    val inningsId: Long,
    val inningsNumber: Int,
    val battingTeam: Team,
    val bowlingTeam: Team,
    val totalRuns: Int = 0,
    val wickets: Int = 0,
    val legalBalls: Int = 0,
    val totalOvers: Int,
    val extras: ExtrasBreakdown = ExtrasBreakdown(),
    val striker: Player? = null,
    val nonStriker: Player? = null,
    val currentBowler: Player? = null,
    val batterStats: Map<Long, BatterStats> = emptyMap(),
    val bowlerStats: Map<Long, BowlerStats> = emptyMap(),
    val currentPartnership: Partnership? = null,
    val fallOfWickets: List<FallOfWicket> = emptyList(),
    val ballHistory: List<BallEvent> = emptyList(),
    val targetRuns: Int? = null,
    val isInningsComplete: Boolean = false
) {
    val overNumber: Int get() = legalBalls / 6
    val ballInOver: Int get() = legalBalls % 6
    val oversText: String get() = "$overNumber.$ballInOver"
    val currentRunRate: Double get() {
        val overs = legalBalls / 6.0
        return if (overs == 0.0) 0.0 else totalRuns / overs
    }
    val requiredRunRate: Double get() {
        val target = targetRuns ?: return 0.0
        val runsNeeded = target - totalRuns
        val ballsLeft = (totalOvers * 6) - legalBalls
        return if (ballsLeft == 0) 0.0 else (runsNeeded * 6.0) / ballsLeft
    }
    val remainingBalls: Int get() = (totalOvers * 6) - legalBalls
    val isChasing: Boolean get() = targetRuns != null
}

data class BallEvent(
    val id: Long = 0,
    val inningsId: Long,
    val sequenceNumber: Int,
    val overNumber: Int,
    val ballInOver: Int,
    val batsman: Player,
    val nonStriker: Player,
    val bowler: Player,
    val runsScored: Int = 0,
    val extrasType: ExtrasType? = null,
    val extrasRuns: Int = 0,
    val isWicket: Boolean = false,
    val dismissalType: DismissalType? = null,
    val outBatsman: Player? = null,
    val newBatsman: Player? = null,
    val isLegalBall: Boolean = true
) {
    val totalRuns: Int get() = runsScored + extrasRuns
    val displayText: String get() = when {
        isWicket && extrasType == ExtrasType.NO_BALL -> "W+NB"
        isWicket -> "W"
        extrasType == ExtrasType.WIDE -> "Wd${if (extrasRuns > 1) "+${extrasRuns - 1}" else ""}"
        extrasType == ExtrasType.NO_BALL -> "NB${if (runsScored > 0) "+$runsScored" else ""}"
        extrasType == ExtrasType.BYE -> "B$extrasRuns"
        extrasType == ExtrasType.LEG_BYE -> "LB$extrasRuns"
        runsScored == 4 -> "4"
        runsScored == 6 -> "6"
        runsScored == 0 -> "•"
        else -> "$runsScored"
    }
}

data class MatchSummary(
    val match: MatchEntity,
    val teamA: Team,
    val teamB: Team,
    val firstInnings: InningsEntity?,
    val secondInnings: InningsEntity?,
    val winner: Team?
)
