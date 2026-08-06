package com.example.cricketscorerpro.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cricketscorerpro.data.local.entity.InningsEntity
import com.example.cricketscorerpro.data.local.entity.MatchEntity
import com.example.cricketscorerpro.domain.usecase.CreateInningsUseCase
import com.example.cricketscorerpro.domain.usecase.CreateMatchUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MatchSetupUiState(
    val isLoading: Boolean = false,
    val createdMatchId: Long? = null,
    val createdInningsId: Long? = null,
    val error: String? = null
)

class MatchViewModel(
    private val createMatch: CreateMatchUseCase,
    private val createInnings: CreateInningsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MatchSetupUiState())
    val uiState: StateFlow<MatchSetupUiState> = _uiState.asStateFlow()

    fun setupMatch(
        teamAId: Long,
        teamBId: Long,
        overs: Int,
        tossWinnerId: Long,
        tossDecision: String,
        matchName: String = "Friendly Match",
        venue: String = "Local Ground",
        openerStrikerId: Long,
        openerNonStrikerId: Long,
        openerBowlerId: Long
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val match = MatchEntity(
                    teamAId = teamAId,
                    teamBId = teamBId,
                    totalOvers = overs,
                    tossWinnerId = tossWinnerId,
                    tossDecision = tossDecision,
                    matchName = matchName,
                    venue = venue,
                    status = "IN_PROGRESS"
                )
                val matchId = createMatch(match)

                val battingTeamId = if (tossDecision == "BAT") tossWinnerId else if (tossWinnerId == teamAId) teamBId else teamAId
                val bowlingTeamId = if (battingTeamId == teamAId) teamBId else teamAId

                val innings = InningsEntity(
                    matchId = matchId,
                    inningsNumber = 1,
                    battingTeamId = battingTeamId,
                    bowlingTeamId = bowlingTeamId,
                    openingStrikerId = openerStrikerId,
                    openingNonStrikerId = openerNonStrikerId,
                    openingBowlerId = openerBowlerId
                )
                val inningsId = createInnings(innings)

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        createdMatchId = matchId,
                        createdInningsId = inningsId
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun clearState() {
        _uiState.value = MatchSetupUiState()
    }
}
