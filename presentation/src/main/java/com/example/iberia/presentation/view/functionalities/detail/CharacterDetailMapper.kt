package com.example.iberia.presentation.view.functionalities.detail

import com.example.iberia.domain.model.CharacterDetailBusiness

fun CharacterDetailBusiness.toViewEntity(): CharacterDetailViewEntity = CharacterDetailViewEntity(
    id = id,
    name = name,
    status = status,
    species = species,
    origin = origin,
    imageUrl = imageUrl,
)
