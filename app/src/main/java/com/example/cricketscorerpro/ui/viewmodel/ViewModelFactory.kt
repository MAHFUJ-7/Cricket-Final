package com.example.cricketscorerpro.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.cricketscorerpro.di.AppContainer

class ViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TeamViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TeamViewModel(
                container.getAllTeamsUseCase,
                container.saveTeamUseCase,
                container.updateTeamUseCase,
                container.deleteTeamUseCase,
                container.savePlayerUseCase,
                container.updatePlayerUseCase,
                container.deletePlayerUseCase,
                container.getPlayersForTeamUseCase,
                container.getTeamWithPlayersUseCase
            ) as T
        }
        if (modelClass.isAssignableFrom(ScoringViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ScoringViewModel(
                container.getLiveMatchStateUseCase,
                container.recordBallUseCase,
                container.matchEngine,
                container.undoRedoManager
            ) as T
        }
        if (modelClass.isAssignableFrom(MatchViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MatchViewModel(
                container.createMatchUseCase,
                container.createInningsUseCase
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
