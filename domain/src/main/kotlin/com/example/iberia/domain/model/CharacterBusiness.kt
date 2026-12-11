package com.example.iberia.domain.model

data class CharacterBusiness(
    val id: Int,
    val name: String,
    val species: String,
    val imageUrl: String? = null,
)
