package com.example.cricketscorerpro.ui.setup

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.cricketscorerpro.ui.viewmodel.MatchViewModel
import com.example.cricketscorerpro.ui.viewmodel.TeamViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchSetupScreen(
    matchViewModel: MatchViewModel,
    teamViewModel: TeamViewModel,
    onNavigateToScoring: (Long) -> Unit
) {
    val uiState by matchViewModel.uiState.collectAsState()
    val teamState by teamViewModel.teamUiState.collectAsState()

    var selectedTeamA by remember { mutableStateOf<Long?>(null) }
    var selectedTeamB by remember { mutableStateOf<Long?>(null) }
    var overs by remember { mutableStateOf("20") }
    var tossWinner by remember { mutableStateOf<Long?>(null) }
    var tossDecision by remember { mutableStateOf("BAT") }

    LaunchedEffect(uiState.createdInningsId) {
        uiState.createdInningsId?.let {
            onNavigateToScoring(it)
            matchViewModel.clearState()
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Match Setup") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Select Teams", style = MaterialTheme.typography.titleMedium)
            
            // In a full implementation, these would be dropdowns populated from teamState.teams
            OutlinedTextField(
                value = selectedTeamA?.toString() ?: "",
                onValueChange = { selectedTeamA = it.toLongOrNull() },
                label = { Text("Team A ID (Check teams screen)") },
                modifier = Modifier.fillMaxWidth()
            )
            
            OutlinedTextField(
                value = selectedTeamB?.toString() ?: "",
                onValueChange = { selectedTeamB = it.toLongOrNull() },
                label = { Text("Team B ID") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = overs,
                onValueChange = { overs = it },
                label = { Text("Total Overs") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    if (selectedTeamA != null && selectedTeamB != null) {
                        matchViewModel.setupMatch(
                            teamAId = selectedTeamA!!,
                            teamBId = selectedTeamB!!,
                            overs = overs.toIntOrNull() ?: 20,
                            tossWinnerId = selectedTeamA!!,
                            tossDecision = "BAT",
                            openerStrikerId = 1L, // Using dummy IDs for players for now as selecting them all requires a complex UI
                            openerNonStrikerId = 2L,
                            openerBowlerId = 3L
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                } else {
                    Text("Start Match")
                }
            }
        }
    }
}
