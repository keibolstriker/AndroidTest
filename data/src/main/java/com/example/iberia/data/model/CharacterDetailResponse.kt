package com.example.iberia.data.model

import androidx.annotation.Keep

@Keep
data class CharacterDetailResponse(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val origin: CharacterOriginResponse,
    val image: String? = null,
)

@Keep
data class CharacterOriginResponse(val name: String)
