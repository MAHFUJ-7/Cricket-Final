package com.example.cricketscorerpro.domain.usecase

import com.example.cricketscorerpro.data.local.entity.PlayerEntity
import com.example.cricketscorerpro.data.local.entity.TeamEntity
import com.example.cricketscorerpro.domain.model.PlayerRole
import com.example.cricketscorerpro.domain.repository.ITeamRepository
import kotlinx.coroutines.flow.Flow


class GetAllTeamsUseCase constructor(private val repo: ITeamRepository) {
    operator fun invoke(): Flow<List<TeamEntity>> = repo.getAllTeams()
}

class GetTeamWithPlayersUseCase constructor(private val repo: ITeamRepository) {
    suspend operator fun invoke(teamId: Long): Pair<TeamEntity?, List<PlayerEntity>> {
        val team = repo.getTeamById(teamId)
        val players = repo.getPlayersForTeamOnce(teamId)
        return Pair(team, players)
    }
}

class SaveTeamUseCase constructor(private val repo: ITeamRepository) {
    suspend operator fun invoke(team: TeamEntity): Long = repo.insertTeam(team)
}

class UpdateTeamUseCase constructor(private val repo: ITeamRepository) {
    suspend operator fun invoke(team: TeamEntity) = repo.updateTeam(team)
}

class DeleteTeamUseCase constructor(private val repo: ITeamRepository) {
    suspend operator fun invoke(team: TeamEntity) = repo.deleteTeam(team)
}

class SavePlayerUseCase constructor(private val repo: ITeamRepository) {
    suspend operator fun invoke(player: PlayerEntity): Long = repo.insertPlayer(player)
}

class UpdatePlayerUseCase constructor(private val repo: ITeamRepository) {
    suspend operator fun invoke(player: PlayerEntity) = repo.updatePlayer(player)
}

class DeletePlayerUseCase constructor(private val repo: ITeamRepository) {
    suspend operator fun invoke(player: PlayerEntity) = repo.deletePlayer(player)
}

class GetPlayersForTeamUseCase constructor(private val repo: ITeamRepository) {
    operator fun invoke(teamId: Long): Flow<List<PlayerEntity>> = repo.getPlayersForTeam(teamId)
    suspend fun once(teamId: Long): List<PlayerEntity> = repo.getPlayersForTeamOnce(teamId)
}
