package com.example.rickandmorty.data

import com.example.rickandmorty.model.CharacterDto
import com.example.rickandmorty.model.CharactersResponse
import com.example.rickandmorty.model.EpisodeDto
import com.example.rickandmorty.network.RickAndMortyApiService

interface RickAndMortyRepository {
    suspend fun getCharacters(page: Int): CharactersResponse
    suspend fun getCharacterById(id: Int): CharacterDto
    suspend fun getEpisodesByUrls(urls: List<String>): List<EpisodeDto>
}

class NetworkRickAndMortyRepository(
    private val apiService: RickAndMortyApiService
) : RickAndMortyRepository {

    override suspend fun getCharacters(page: Int): CharactersResponse {
        return apiService.getCharacters(page)
    }

    override suspend fun getCharacterById(id: Int): CharacterDto {
        return apiService.getCharacterById(id)
    }

    override suspend fun getEpisodesByUrls(urls: List<String>): List<EpisodeDto> {
        val ids = urls.mapNotNull { it.substringAfterLast("/").takeIf { id -> id.isNotBlank() } }
        return when {
            ids.isEmpty() -> emptyList()
            ids.size == 1 -> listOf(apiService.getSingleEpisode(ids.first()))
            else -> apiService.getMultipleEpisodes(ids.joinToString(","))
        }
    }
}