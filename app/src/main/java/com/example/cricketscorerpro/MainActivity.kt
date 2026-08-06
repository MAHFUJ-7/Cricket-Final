package com.example.cricketscorerpro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.cricketscorerpro.theme.CricketScorerProTheme
import com.example.cricketscorerpro.ui.scoring.ScoringScreen
import com.example.cricketscorerpro.ui.teams.PlayerManagementScreen
import com.example.cricketscorerpro.ui.teams.TeamManagementScreen
import com.example.cricketscorerpro.ui.viewmodel.ScoringViewModel
import com.example.cricketscorerpro.ui.viewmodel.TeamViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val appContainer = (application as CricketScorerProApp).container

        setContent {
            CricketScorerProTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(appContainer)
                }
            }
        }
    }
}

@Composable
fun AppNavigation(container: com.example.cricketscorerpro.di.AppContainer) {
    val navController = rememberNavController()
    
    // In a real app we'd use a ViewModelFactory. Using default constructor here for demo due to manual DI conversion.
    // For manual DI in Compose, we usually pass dependencies or use a custom factory.
    // Given the constraints and the manual DI switch, we'll instantiate standard view models and pass them.
    
    NavHost(navController = navController, startDestination = "teams") {
        composable("teams") {
            // Need a factory for ViewModel in production, here we instantiate manually or use default if empty constructor
            // To keep it simple after removing Hilt, let's just pass the use cases to a factory
            val teamViewModel: TeamViewModel = viewModel(factory = com.example.cricketscorerpro.ui.viewmodel.ViewModelFactory(container))
            TeamManagementScreen(
                viewModel = teamViewModel,
                onNavigateBack = { navController.popBackStack() },
                onTeamClick = { teamId ->
                    navController.navigate("players/$teamId")
                }
            )
        }
        composable(
            route = "players/{teamId}",
            arguments = listOf(navArgument("teamId") { type = NavType.LongType })
        ) { backStackEntry ->
            val teamId = backStackEntry.arguments?.getLong("teamId") ?: 0L
            val teamViewModel: TeamViewModel = viewModel(factory = com.example.cricketscorerpro.ui.viewmodel.ViewModelFactory(container))
            PlayerManagementScreen(
                teamId = teamId,
                viewModel = teamViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = "scoring/{inningsId}",
            arguments = listOf(navArgument("inningsId") { type = NavType.LongType })
        ) { backStackEntry ->
            val inningsId = backStackEntry.arguments?.getLong("inningsId") ?: 0L
            val scoringViewModel: ScoringViewModel = viewModel(factory = com.example.cricketscorerpro.ui.viewmodel.ViewModelFactory(container))
            ScoringScreen(
                inningsId = inningsId,
                viewModel = scoringViewModel
            )
        }
    }
}
