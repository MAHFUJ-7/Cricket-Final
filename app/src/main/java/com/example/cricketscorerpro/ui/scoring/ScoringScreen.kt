package com.example.cricketscorerpro.ui.scoring

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cricketscorerpro.domain.model.LiveMatchState
import com.example.cricketscorerpro.ui.viewmodel.ScoringViewModel

@Composable
fun ScoringScreen(
    inningsId: Long,
    viewModel: ScoringViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // Assuming we've loaded the innings
    if (uiState.liveState == null && !uiState.isLoading) {
        viewModel.loadInnings(inningsId)
    }

    Scaffold(
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("Live Scoring") },
                actions = {
                    TextButton(onClick = { /* undo */ }, enabled = uiState.canUndo) { Text("Undo") }
                    TextButton(onClick = { /* redo */ }, enabled = uiState.canRedo) { Text("Redo") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            uiState.liveState?.let { state ->
                ScoreboardHeader(state)
                Spacer(modifier = Modifier.height(16.dp))
                ActionButtonsPanel(
                    onRuns = { viewModel.recordRuns(it) },
                    onWicket = { viewModel.recordWicket("CAUGHT", null, null) }
                )
            } ?: run {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }
        }
    }
}

@Composable
fun ScoreboardHeader(state: LiveMatchState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${state.battingTeam.name} vs ${state.bowlingTeam.name}",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${state.totalRuns}/${state.wickets}",
                style = MaterialTheme.typography.displayLarge
            )
            Text(
                text = "Overs: ${state.oversText} / ${state.totalOvers}",
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}

@Composable
fun ActionButtonsPanel(onRuns: (Int) -> Unit, onWicket: () -> Unit) {
    Column {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { onRuns(0) }, modifier = Modifier.weight(1f)) { Text("0") }
            Button(onClick = { onRuns(1) }, modifier = Modifier.weight(1f)) { Text("1") }
            Button(onClick = { onRuns(2) }, modifier = Modifier.weight(1f)) { Text("2") }
            Button(onClick = { onRuns(3) }, modifier = Modifier.weight(1f)) { Text("3") }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { onRuns(4) }, modifier = Modifier.weight(1f)) { Text("4") }
            Button(onClick = { onRuns(6) }, modifier = Modifier.weight(1f)) { Text("6") }
            Button(onClick = { onWicket() }, modifier = Modifier.weight(2f), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) { Text("WICKET") }
        }
    }
}
