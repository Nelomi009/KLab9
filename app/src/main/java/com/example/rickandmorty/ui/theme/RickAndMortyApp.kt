package com.example.rickandmorty.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.rickandmorty.ui.screens.CharacterDetailScreen
import com.example.rickandmorty.ui.screens.CharacterDetailViewModel
import com.example.rickandmorty.ui.screens.CharactersScreen
import com.example.rickandmorty.ui.screens.CharactersViewModel

@Composable
fun RickAndMortyApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "characters"
    ) {
        composable(route = "characters") {
            val viewModel: CharactersViewModel = viewModel(factory = CharactersViewModel.Factory)
            val uiState by viewModel.uiState.collectAsState()

            CharactersScreen(
                uiState = uiState,
                onCharacterClick = { characterId ->
                    navController.navigate("character/$characterId")
                },
                onLoadMore = { viewModel.loadNextPage() }
            )
        }

        composable(
            route = "character/{characterId}",
            arguments = listOf(navArgument("characterId") { type = NavType.IntType })
        ) { backStackEntry ->
            val characterId = backStackEntry.arguments?.getInt("characterId") ?: return@composable
            val viewModel: CharacterDetailViewModel = viewModel(
                factory = CharacterDetailViewModel.provideFactory(characterId)
            )
            val uiState by viewModel.uiState.collectAsState()

            CharacterDetailScreen(
                uiState = uiState,
                onBackClick = { navController.navigateUp() },
                onRetry = { viewModel.loadCharacterDetails() }
            )
        }
    }
}