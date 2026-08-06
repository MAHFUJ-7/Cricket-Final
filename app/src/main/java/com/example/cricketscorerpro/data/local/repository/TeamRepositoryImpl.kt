package com.example.cricketscorerpro.data.local.repository

import com.example.cricketscorerpro.data.local.dao.TeamDao
import com.example.cricketscorerpro.data.local.entity.*
import com.example.cricketscorerpro.domain.repository.ITeamRepository
import kotlinx.coroutines.flow.Flow


class TeamRepositoryImpl constructor(
    private val teamDao: TeamDao
) : ITeamRepository {
    override fun getAllTeams(): Flow<List<TeamEntity>> = teamDao.getAllTeams()
    override suspend fun getTeamById(id: Long): TeamEntity? = teamDao.getTeamById(id)
    override suspend fun insertTeam(team: TeamEntity): Long = teamDao.insertTeam(team)
    override suspend fun updateTeam(team: TeamEntity) = teamDao.updateTeam(team)
    override suspend fun deleteTeam(team: TeamEntity) = teamDao.deleteTeam(team)
    override fun getPlayersForTeam(teamId: Long): Flow<List<PlayerEntity>> = teamDao.getPlayersForTeam(teamId)
    override suspend fun getPlayersForTeamOnce(teamId: Long): List<PlayerEntity> = teamDao.getPlayersForTeamOnce(teamId)
    override suspend fun getPlayerById(id: Long): PlayerEntity? = teamDao.getPlayerById(id)
    override suspend fun insertPlayer(player: PlayerEntity): Long = teamDao.insertPlayer(player)
    override suspend fun updatePlayer(player: PlayerEntity) = teamDao.updatePlayer(player)
    override suspend fun deletePlayer(player: PlayerEntity) = teamDao.deletePlayer(player)
    override suspend fun getPlayersByIds(ids: List<Long>): List<PlayerEntity> = teamDao.getPlayersByIds(ids)
}
