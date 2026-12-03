package com.example.rickandmorty.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.rickandmorty.RickAndMortyApplication
import com.example.rickandmorty.data.RickAndMortyRepository
import com.example.rickandmorty.model.CharacterDto
import com.example.rickandmorty.model.EpisodeDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CharacterDetailUiState(
    val character: CharacterDto? = null,
    val episodes: List<EpisodeDto> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class CharacterDetailViewModel(
    private val repository: RickAndMortyRepository,
    private val characterId: Int
) : ViewModel() {

    private val _uiState = MutableStateFlow(CharacterDetailUiState())
    val uiState: StateFlow<CharacterDetailUiState> = _uiState.asStateFlow()

    init {
        loadCharacterDetails()
    }

    fun loadCharacterDetails() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            try {
                val character = repository.getCharacterById(characterId)
                val episodes = repository.getEpisodesByUrls(character.episode)
                _uiState.update {
                    it.copy(
                        character = character,
                        episodes = episodes,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage ?: "Ошибка загрузки персонажа"
                    )
                }
            }
        }
    }

    companion object {
        fun provideFactory(characterId: Int): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as RickAndMortyApplication)
                CharacterDetailViewModel(
                    repository = application.container.repository,
                    characterId = characterId
                )
            }
        }
    }
}