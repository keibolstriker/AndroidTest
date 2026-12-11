package com.example.iberia.data.mapper

import com.example.iberia.data.model.CharacterResponse
import com.example.iberia.data.model.CharacterDetailResponse
import com.example.iberia.domain.model.CharacterBusiness
import com.example.iberia.domain.model.CharacterDetailBusiness

fun CharacterResponse.toBusiness(): CharacterBusiness = CharacterBusiness(id, name, species, image)

fun CharacterDetailResponse.toDetailBusiness(): CharacterDetailBusiness = CharacterDetailBusiness(
    id = id,
    name = name,
    status = status,
    species = species,
    origin = origin.name,
    imageUrl = image,
)
