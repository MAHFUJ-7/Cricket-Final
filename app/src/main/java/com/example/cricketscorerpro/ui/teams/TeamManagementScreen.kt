package com.example.cricketscorerpro.ui.teams

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.cricketscorerpro.data.local.entity.TeamEntity
import com.example.cricketscorerpro.ui.viewmodel.TeamViewModel
import com.example.cricketscorerpro.theme.CricketGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamManagementScreen(
    viewModel: TeamViewModel,
    onNavigateBack: () -> Unit,
    onTeamClick: (Long) -> Unit
) {
    val uiState by viewModel.teamUiState.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Teams") },
                navigationIcon = {
                    // Back button here typically if needed, but not specified in basic scaffold yet.
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreateDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Team")
            }
        }
    ) { padding ->
        if (uiState.isLoading) {
            CircularProgressIndicator()
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                items(uiState.teams) { team ->
                    TeamItem(team = team, onClick = { onTeamClick(team.id) })
                }
            }
        }

        if (showCreateDialog) {
            CreateTeamDialog(
                onDismiss = { showCreateDialog = false },
                onCreate = { name ->
                    viewModel.createTeam(name, CricketGreen.value.toLong())
                    showCreateDialog = false
                }
            )
        }
    }
}

@Composable
fun TeamItem(team: TeamEntity, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Text(text = team.name, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
fun CreateTeamDialog(
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit
) {
    var teamName by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create New Team") },
        text = {
            OutlinedTextField(
                value = teamName,
                onValueChange = { teamName = it },
                label = { Text("Team Name") },
                singleLine = true
            )
        },
        confirmButton = {
            Button(onClick = { if (teamName.isNotBlank()) onCreate(teamName) }) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
