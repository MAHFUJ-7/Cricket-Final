package com.example.cricketscorerpro.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cricketscorerpro.data.local.entity.PlayerEntity
import com.example.cricketscorerpro.data.local.entity.TeamEntity
import com.example.cricketscorerpro.domain.usecase.*

import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch


data class TeamUiState(
    val teams: List<TeamEntity> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val message: String? = null
)

data class PlayerUiState(
    val players: List<PlayerEntity> = emptyList(),
    val team: TeamEntity? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)


class TeamViewModel constructor(
    private val getAllTeams: GetAllTeamsUseCase,
    private val saveTeam: SaveTeamUseCase,
    private val updateTeam: UpdateTeamUseCase,
    private val deleteTeam: DeleteTeamUseCase,
    private val savePlayer: SavePlayerUseCase,
    private val updatePlayer: UpdatePlayerUseCase,
    private val deletePlayer: DeletePlayerUseCase,
    private val getPlayersForTeam: GetPlayersForTeamUseCase,
    private val getTeamWithPlayers: GetTeamWithPlayersUseCase
) : ViewModel() {

    private val _teamUiState = MutableStateFlow(TeamUiState(isLoading = true))
    val teamUiState: StateFlow<TeamUiState> = _teamUiState.asStateFlow()

    private val _playerUiState = MutableStateFlow(PlayerUiState(isLoading = false))
    val playerUiState: StateFlow<PlayerUiState> = _playerUiState.asStateFlow()

    init {
        loadTeams()
    }

    private fun loadTeams() {
        viewModelScope.launch {
            getAllTeams().collect { teams ->
                _teamUiState.update { it.copy(teams = teams, isLoading = false) }
            }
        }
    }

    fun loadPlayersForTeam(teamId: Long) {
        viewModelScope.launch {
            _playerUiState.update { it.copy(isLoading = true) }
            val (team, _) = getTeamWithPlayers(teamId)
            _playerUiState.update { it.copy(team = team, isLoading = false) }
            getPlayersForTeam(teamId).collect { players ->
                _playerUiState.update { it.copy(players = players) }
            }
        }
    }

    fun createTeam(name: String, logoColor: Long) {
        viewModelScope.launch {
            saveTeam(TeamEntity(name = name, logoColor = logoColor))
            _teamUiState.update { it.copy(message = "Team \"$name\" created!") }
        }
    }

    fun editTeam(team: TeamEntity) {
        viewModelScope.launch {
            updateTeam(team)
            _teamUiState.update { it.copy(message = "Team updated") }
        }
    }

    fun removeTeam(team: TeamEntity) {
        viewModelScope.launch {
            deleteTeam(team)
            _teamUiState.update { it.copy(message = "Team deleted") }
        }
    }

    fun addPlayer(teamId: Long, name: String, role: String, jerseyNumber: Int) {
        viewModelScope.launch {
            savePlayer(PlayerEntity(teamId = teamId, name = name, role = role, jerseyNumber = jerseyNumber))
            _playerUiState.update { it.copy(/* trigger recompose */ isLoading = false) }
        }
    }

    fun editPlayer(player: PlayerEntity) {
        viewModelScope.launch { updatePlayer(player) }
    }

    fun removePlayer(player: PlayerEntity) {
        viewModelScope.launch { deletePlayer(player) }
    }

    fun clearMessage() {
        _teamUiState.update { it.copy(message = null, error = null) }
    }
}
