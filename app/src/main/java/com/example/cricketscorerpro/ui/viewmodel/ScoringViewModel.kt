package com.example.cricketscorerpro.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cricketscorerpro.data.local.entity.BallEventEntity
import com.example.cricketscorerpro.data.local.entity.InningsEntity
import com.example.cricketscorerpro.data.local.entity.MatchEntity
import com.example.cricketscorerpro.domain.engine.MatchEngine
import com.example.cricketscorerpro.domain.engine.NextBallContext
import com.example.cricketscorerpro.domain.model.ExtrasType
import com.example.cricketscorerpro.domain.model.LiveMatchState
import com.example.cricketscorerpro.domain.usecase.GetLiveMatchStateUseCase
import com.example.cricketscorerpro.domain.usecase.RecordBallUseCase
import com.example.cricketscorerpro.domain.usecase.UndoRedoManager

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


data class ScoringUiState(
    val liveState: LiveMatchState? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val nextBallContext: NextBallContext? = null,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false
)


class ScoringViewModel constructor(
    private val getLiveMatchState: GetLiveMatchStateUseCase,
    private val recordBall: RecordBallUseCase,
    private val matchEngine: MatchEngine,
    private val undoRedoManager: UndoRedoManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScoringUiState(isLoading = true))
    val uiState: StateFlow<ScoringUiState> = _uiState.asStateFlow()

    fun loadInnings(inningsId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val state = getLiveMatchState(inningsId)
            val nextContext = matchEngine.getNextBallContext(inningsId)
            _uiState.update {
                it.copy(
                    liveState = state,
                    nextBallContext = nextContext,
                    isLoading = false,
                    canUndo = undoRedoManager.canUndo,
                    canRedo = undoRedoManager.canRedo
                )
            }
        }
    }

    fun recordRuns(runs: Int) {
        recordDelivery(runs = runs)
    }

    fun recordExtra(type: ExtrasType, extraRuns: Int = 1) {
        val runsScored = if (type == ExtrasType.BYE || type == ExtrasType.LEG_BYE) 0 else 0
        recordDelivery(
            runs = runsScored,
            extrasType = type.name,
            extrasRuns = extraRuns,
            isLegal = (type == ExtrasType.BYE || type == ExtrasType.LEG_BYE)
        )
    }

    fun recordWicket(dismissalType: String, newBatsmanId: Long?, outBatsmanId: Long?) {
        val state = _uiState.value.liveState ?: return
        val context = _uiState.value.nextBallContext ?: return

        val event = BallEventEntity(
            inningsId = state.inningsId,
            sequenceNumber = context.sequenceNumber,
            overNumber = context.overNumber,
            ballInOver = context.ballInOver,
            batsmanId = context.striker?.id ?: 0,
            nonStrikerId = context.nonStriker?.id ?: 0,
            bowlerId = context.bowler?.id ?: 0,
            runsScored = 0,
            isWicket = true,
            dismissalType = dismissalType,
            newBatsmanId = newBatsmanId,
            outBatsmanId = outBatsmanId,
            isLegalBall = true
        )

        executeBallEvent(event)
    }

    private fun recordDelivery(
        runs: Int,
        extrasType: String? = null,
        extrasRuns: Int = 0,
        isLegal: Boolean = true
    ) {
        val state = _uiState.value.liveState ?: return
        val context = _uiState.value.nextBallContext ?: return

        val event = BallEventEntity(
            inningsId = state.inningsId,
            sequenceNumber = context.sequenceNumber,
            overNumber = context.overNumber,
            ballInOver = context.ballInOver,
            batsmanId = context.striker?.id ?: 0,
            nonStrikerId = context.nonStriker?.id ?: 0,
            bowlerId = context.bowler?.id ?: 0,
            runsScored = runs,
            extrasType = extrasType,
            extrasRuns = extrasRuns,
            isLegalBall = isLegal
        )

        executeBallEvent(event)
    }

    private fun executeBallEvent(event: BallEventEntity) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            undoRedoManager.pushUndo(event)
            val newState = recordBall(event)
            val nextContext = matchEngine.getNextBallContext(event.inningsId)
            _uiState.update {
                it.copy(
                    liveState = newState,
                    nextBallContext = nextContext,
                    isLoading = false,
                    canUndo = undoRedoManager.canUndo,
                    canRedo = undoRedoManager.canRedo
                )
            }
        }
    }
}
