package com.example.cricketscorerpro.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "teams")
data class TeamEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val logoColor: Long = 0xFF2E7D32L,
    val createdAt: Long = System.currentTimeMillis()
)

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
    val role: String,
    val jerseyNumber: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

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
    val tossDecision: String = "BAT",
    val status: String = "SETUP",
    val winnerId: Long? = null,
    val winMarginRuns: Int? = null,
    val winMarginWickets: Int? = null,
    val manOfTheMatchId: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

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
    val inningsNumber: Int,
    val battingTeamId: Long,
    val bowlingTeamId: Long,
    val totalRuns: Int = 0,
    val wickets: Int = 0,
    val legalBalls: Int = 0,
    val extrasWides: Int = 0,
    val extrasNoBalls: Int = 0,
    val extrasByes: Int = 0,
    val extrasLegByes: Int = 0,
    val targetRuns: Int? = null,
    val openingStrikerId: Long = 0,
    val openingNonStrikerId: Long = 0,
    val openingBowlerId: Long = 0,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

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
    val sequenceNumber: Int,
    val overNumber: Int,
    val ballInOver: Int,
    val batsmanId: Long,
    val nonStrikerId: Long,
    val bowlerId: Long,
    val runsScored: Int = 0,
    val extrasType: String? = null,
    val extrasRuns: Int = 0,
    val isWicket: Boolean = false,
    val dismissalType: String? = null,
    val outBatsmanId: Long? = null,
    val fielderPlayerId: Long? = null,
    val newBatsmanId: Long? = null,
    val strikerChangedAfter: Boolean = false,
    val isLegalBall: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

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
    val runsScored: Int = 0,
    val ballsFaced: Int = 0,
    val fours: Int = 0,
    val sixes: Int = 0,
    val isDismissed: Boolean = false,
    val dismissalType: String? = null,
    val dismissalBowlerId: Long? = null,
    val ballsBowled: Int = 0,
    val runsConceded: Int = 0,
    val wicketsTaken: Int = 0,
    val maidens: Int = 0,
    val widesBowled: Int = 0,
    val noBallsBowled: Int = 0
)
