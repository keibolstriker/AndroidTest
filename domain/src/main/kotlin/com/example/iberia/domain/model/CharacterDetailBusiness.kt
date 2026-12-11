package com.example.iberia.domain.model

data class CharacterDetailBusiness(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val origin: String,
    val imageUrl: String? = null,
)
