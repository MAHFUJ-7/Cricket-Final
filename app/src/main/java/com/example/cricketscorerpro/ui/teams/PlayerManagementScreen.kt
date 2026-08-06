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
import com.example.cricketscorerpro.data.local.entity.PlayerEntity
import com.example.cricketscorerpro.domain.model.PlayerRole
import com.example.cricketscorerpro.ui.viewmodel.TeamViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerManagementScreen(
    teamId: Long,
    viewModel: TeamViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.playerUiState.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }

    LaunchedEffect(teamId) {
        viewModel.loadPlayersForTeam(teamId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(uiState.team?.name ?: "Players") },
                navigationIcon = {
                    // Back button here
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreateDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Player")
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
                items(uiState.players) { player ->
                    PlayerItem(player = player)
                }
            }
        }

        if (showCreateDialog) {
            CreatePlayerDialog(
                onDismiss = { showCreateDialog = false },
                onCreate = { name, role, jerseyNumber ->
                    viewModel.addPlayer(teamId, name, role, jerseyNumber)
                    showCreateDialog = false
                }
            )
        }
    }
}

@Composable
fun PlayerItem(player: PlayerEntity) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = player.name, style = MaterialTheme.typography.titleMedium)
                Text(text = player.role, style = MaterialTheme.typography.bodyMedium)
            }
            Text(text = "#${player.jerseyNumber}", style = MaterialTheme.typography.headlineSmall)
        }
    }
}

@Composable
fun CreatePlayerDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, role: String, jerseyNumber: Int) -> Unit
) {
    var playerName by remember { mutableStateOf("") }
    var jerseyNumber by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(PlayerRole.BATSMAN.name) }
    
    val roles = PlayerRole.values().map { it.name }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Player") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = playerName,
                    onValueChange = { playerName = it },
                    label = { Text("Player Name") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = jerseyNumber,
                    onValueChange = { jerseyNumber = it },
                    label = { Text("Jersey Number") },
                    singleLine = true
                )
                // In a real app this would be a DropdownMenu, using text field for simplicity in plan
                OutlinedTextField(
                    value = selectedRole,
                    onValueChange = { selectedRole = it },
                    label = { Text("Role (BATSMAN, BOWLER, ALL_ROUNDER, WICKET_KEEPER)") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val num = jerseyNumber.toIntOrNull() ?: 0
                if (playerName.isNotBlank()) onCreate(playerName, selectedRole, num)
            }) {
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
