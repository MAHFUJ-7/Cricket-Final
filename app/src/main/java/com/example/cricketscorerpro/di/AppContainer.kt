package com.example.cricketscorerpro.di

import android.content.Context
import androidx.room.Room
import com.example.cricketscorerpro.data.local.database.CricketDatabase
import com.example.cricketscorerpro.data.local.repository.MatchRepositoryImpl
import com.example.cricketscorerpro.data.local.repository.TeamRepositoryImpl
import com.example.cricketscorerpro.domain.engine.MatchEngine
import com.example.cricketscorerpro.domain.repository.IMatchRepository
import com.example.cricketscorerpro.domain.repository.ITeamRepository
import com.example.cricketscorerpro.domain.usecase.*

class AppContainer(private val context: Context) {

    val database: CricketDatabase by lazy {
        Room.databaseBuilder(
            context,
            CricketDatabase::class.java,
            CricketDatabase.DATABASE_NAME
        ).build()
    }

    val teamRepository: ITeamRepository by lazy {
        TeamRepositoryImpl(database.teamDao())
    }

    val matchRepository: IMatchRepository by lazy {
        MatchRepositoryImpl(database.matchDao())
    }

    val matchEngine: MatchEngine by lazy {
        MatchEngine(matchRepository, teamRepository)
    }

    val undoRedoManager: UndoRedoManager by lazy {
        UndoRedoManager()
    }

    // Team Use Cases
    val getAllTeamsUseCase = GetAllTeamsUseCase(teamRepository)
    val getTeamWithPlayersUseCase = GetTeamWithPlayersUseCase(teamRepository)
    val saveTeamUseCase = SaveTeamUseCase(teamRepository)
    val updateTeamUseCase = UpdateTeamUseCase(teamRepository)
    val deleteTeamUseCase = DeleteTeamUseCase(teamRepository)
    val savePlayerUseCase = SavePlayerUseCase(teamRepository)
    val updatePlayerUseCase = UpdatePlayerUseCase(teamRepository)
    val deletePlayerUseCase = DeletePlayerUseCase(teamRepository)
    val getPlayersForTeamUseCase = GetPlayersForTeamUseCase(teamRepository)

    // Match Use Cases
    val getAllMatchesUseCase = GetAllMatchesUseCase(matchRepository)
    val createMatchUseCase = CreateMatchUseCase(matchRepository)
    val updateMatchUseCase = UpdateMatchUseCase(matchRepository)
    val deleteMatchUseCase = DeleteMatchUseCase(matchRepository)
    val createInningsUseCase = CreateInningsUseCase(matchRepository)
    val recordBallUseCase = RecordBallUseCase(matchRepository, matchEngine)
    val editBallEventUseCase = EditBallEventUseCase(matchRepository, matchEngine)
    val deleteBallEventUseCase = DeleteBallEventUseCase(matchRepository, matchEngine)
    val getLiveMatchStateUseCase = GetLiveMatchStateUseCase(matchEngine)
    val getMatchWithDetailsUseCase = GetMatchWithDetailsUseCase(matchRepository, teamRepository)
}
