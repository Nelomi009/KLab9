package com.example.rickandmorty.network

import com.example.rickandmorty.model.CharacterDto
import com.example.rickandmorty.model.CharactersResponse
import com.example.rickandmorty.model.EpisodeDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface RickAndMortyApiService {
    @GET("character")
    suspend fun getCharacters(@Query("page") page: Int): CharactersResponse

    @GET("character/{id}")
    suspend fun getCharacterById(@Path("id") id: Int): CharacterDto

    @GET("episode/{id}")
    suspend fun getSingleEpisode(@Path("id") id: String): EpisodeDto

    @GET("episode/{ids}")
    suspend fun getMultipleEpisodes(@Path("ids") ids: String): List<EpisodeDto>
}