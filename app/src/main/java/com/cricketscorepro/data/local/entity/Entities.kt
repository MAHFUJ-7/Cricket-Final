package com.cricketscorepro.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// ─────────────────────────────────────────────
//  Team Entity
// ─────────────────────────────────────────────
@Entity(tableName = "teams")
data class TeamEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val logoColor: Int = 0xFF2E7D32.toInt(), // default cricket green
    val createdAt: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────
//  Player Entity
// ─────────────────────────────────────────────
@Entity(
    tableName = "players",
    foreignKeys = [ForeignKey(
        entity = TeamEntity::class,
        parentColumns = ["id"],
        childColumns = ["teamId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("teamId")]
)
data class PlayerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val teamId: Long,
    val name: String,
    val role: String, // BATSMAN, BOWLER, ALL_ROUNDER, WICKET_KEEPER
    val jerseyNumber: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────
//  Match Entity
// ─────────────────────────────────────────────
@Entity(
    tableName = "matches",
    foreignKeys = [
        ForeignKey(entity = TeamEntity::class, parentColumns = ["id"], childColumns = ["teamAId"]),
        ForeignKey(entity = TeamEntity::class, parentColumns = ["id"], childColumns = ["teamBId"])
    ],
    indices = [Index("teamAId"), Index("teamBId")]
)
data class MatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val matchName: String,
    val venue: String,
    val date: Long = System.currentTimeMillis(),
    val teamAId: Long,
    val teamBId: Long,
    val totalOvers: Int,
    val tossWinnerId: Long = 0,
    val tossDecision: String = "BAT", // BAT or BOWL
    val status: String = "SETUP", // SETUP, FIRST_INNINGS, SECOND_INNINGS, COMPLETED
    val winnerId: Long? = null,
    val winMarginRuns: Int? = null,
    val winMarginWickets: Int? = null,
    val manOfTheMatchId: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────
//  Innings Entity
// ─────────────────────────────────────────────
@Entity(
    tableName = "innings",
    foreignKeys = [
        ForeignKey(entity = MatchEntity::class, parentColumns = ["id"], childColumns = ["matchId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = TeamEntity::class, parentColumns = ["id"], childColumns = ["battingTeamId"]),
        ForeignKey(entity = TeamEntity::class, parentColumns = ["id"], childColumns = ["bowlingTeamId"])
    ],
    indices = [Index("matchId"), Index("battingTeamId"), Index("bowlingTeamId")]
)
data class InningsEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val matchId: Long,
    val inningsNumber: Int, // 1 or 2
    val battingTeamId: Long,
    val bowlingTeamId: Long,
    val totalRuns: Int = 0,
    val wickets: Int = 0,
    val legalBalls: Int = 0, // total legal balls bowled
    val extrasWides: Int = 0,
    val extrasNoBalls: Int = 0,
    val extrasByes: Int = 0,
    val extrasLegByes: Int = 0,
    val targetRuns: Int? = null, // set for 2nd innings
    val openingStrikerId: Long = 0,
    val openingNonStrikerId: Long = 0,
    val openingBowlerId: Long = 0,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────
//  Ball Event Entity  (one row per delivery)
// ─────────────────────────────────────────────
@Entity(
    tableName = "ball_events",
    foreignKeys = [
        ForeignKey(entity = InningsEntity::class, parentColumns = ["id"], childColumns = ["inningsId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = PlayerEntity::class, parentColumns = ["id"], childColumns = ["batsmanId"]),
        ForeignKey(entity = PlayerEntity::class, parentColumns = ["id"], childColumns = ["bowlerId"])
    ],
    indices = [Index("inningsId"), Index("batsmanId"), Index("bowlerId")]
)
data class BallEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val inningsId: Long,
    val sequenceNumber: Int,       // global sequence in innings (0-based), used for replay
    val overNumber: Int,           // 0-based
    val ballInOver: Int,           // 0-based legal ball number within over (0–5)
    val batsmanId: Long,           // striker for this ball
    val nonStrikerId: Long,        // non-striker for this ball
    val bowlerId: Long,
    val runsScored: Int = 0,       // runs off bat (excludes extras)
    val extrasType: String? = null, // WIDE, NO_BALL, BYE, LEG_BYE, null
    val extrasRuns: Int = 0,       // extra runs (e.g. wide+1)
    val isWicket: Boolean = false,
    val dismissalType: String? = null, // CAUGHT, BOWLED, LBW, RUN_OUT, STUMPED, HIT_WICKET
    val outBatsmanId: Long? = null,    // who got out (may differ from striker on run-out)
    val fielderPlayerId: Long? = null, // catcher / run-out fielder
    val newBatsmanId: Long? = null,    // replacement batsman (if wicket)
    val strikerChangedAfter: Boolean = false, // did strike rotate after this ball?
    val isLegalBall: Boolean = true,   // false for wide/no-ball
    val createdAt: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────
//  Player Stats (per innings, aggregated cache)
// ─────────────────────────────────────────────
@Entity(
    tableName = "player_stats",
    foreignKeys = [
        ForeignKey(entity = InningsEntity::class, parentColumns = ["id"], childColumns = ["inningsId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = PlayerEntity::class, parentColumns = ["id"], childColumns = ["playerId"])
    ],
    indices = [Index("inningsId"), Index("playerId")]
)
data class PlayerStatsEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val inningsId: Long,
    val playerId: Long,
    // Batting
    val runsScored: Int = 0,
    val ballsFaced: Int = 0,
    val fours: Int = 0,
    val sixes: Int = 0,
    val isDismissed: Boolean = false,
    val dismissalType: String? = null,
    val dismissalBowlerId: Long? = null,
    // Bowling
    val ballsBowled: Int = 0,
    val runsConceded: Int = 0,
    val wicketsTaken: Int = 0,
    val maidens: Int = 0,
    val widesBowled: Int = 0,
    val noBallsBowled: Int = 0
)
