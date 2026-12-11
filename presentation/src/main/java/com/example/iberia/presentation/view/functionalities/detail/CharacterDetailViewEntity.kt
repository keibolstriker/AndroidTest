package com.example.iberia.presentation.view.functionalities.detail

data class CharacterDetailViewEntity(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val origin: String,
    val imageUrl: String? = null,
)
