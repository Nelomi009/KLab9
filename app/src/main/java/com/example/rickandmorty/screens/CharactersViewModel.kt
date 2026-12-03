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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CharactersUiState(
    val characters: List<CharacterDto> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val errorMessage: String? = null,
    val canLoadMore: Boolean = true
)

class CharactersViewModel(
    private val repository: RickAndMortyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CharactersUiState())
    val uiState: StateFlow<CharactersUiState> = _uiState.asStateFlow()

    private var currentPage = 1
    private var isRequestInProgress = false

    init {
        loadNextPage()
    }

    fun loadNextPage() {
        if (isRequestInProgress || !_uiState.value.canLoadMore) return

        isRequestInProgress = true
        val isFirstPage = currentPage == 1

        _uiState.update {
            it.copy(
                isLoading = isFirstPage,
                isLoadingMore = !isFirstPage,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            try {
                val response = repository.getCharacters(currentPage)
                currentPage++
                _uiState.update { state ->
                    state.copy(
                        characters = state.characters + response.results,
                        isLoading = false,
                        isLoadingMore = false,
                        canLoadMore = response.info.next != null
                    )
                }
            } catch (e: Exception) {
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        isLoadingMore = false,
                        errorMessage = e.localizedMessage ?: "Ошибка загрузки данных"
                    )
                }
            } finally {
                isRequestInProgress = false
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as RickAndMortyApplication)
                CharactersViewModel(repository = application.container.repository)
            }
        }
    }
}