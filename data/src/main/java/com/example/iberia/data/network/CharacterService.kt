package com.example.iberia.data.network

import com.example.iberia.data.model.CharacterPageResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface CharacterService {
    @GET("character/")
    suspend fun searchCharacters(@Query("name") name: String): CharacterPageResponse
}
