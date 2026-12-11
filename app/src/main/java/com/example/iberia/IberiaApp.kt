package com.example.iberia

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.iberia.presentation.view.functionalities.detail.CharacterDetailScreen
import com.example.iberia.presentation.view.functionalities.search.SearchScreen
import com.example.iberia.presentation.view.functionalities.search.SearchViewModel

@Composable
fun IberiaApp() {
    val navController = rememberNavController()
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            NavHost(navController = navController, startDestination = SEARCH_ROUTE) {
                composable(SEARCH_ROUTE) {
                    val viewModel: SearchViewModel = hiltViewModel()
                    val query by viewModel.query.collectAsStateWithLifecycle()
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    SearchScreen(
                        query = query,
                        uiState = uiState,
                        onQueryChanged = viewModel::onQueryChanged,
                        onRetry = viewModel::retry,
                        onCharacterSelected = { navController.navigate("character/${it.id}") },
                    )
                }
                composable(
                    route = DETAIL_ROUTE,
                    arguments = listOf(navArgument(CHARACTER_ID) { type = NavType.IntType }),
                ) { entry ->
                    CharacterDetailScreen(
                        id = entry.arguments?.getInt(CHARACTER_ID) ?: return@composable,
                        onBack = { navController.navigateUp() },
                    )
                }
            }
        }
    }
}

private const val SEARCH_ROUTE = "search"
private const val DETAIL_ROUTE = "character/{id}"
private const val CHARACTER_ID = "id"
