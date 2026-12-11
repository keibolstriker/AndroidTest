package com.example.iberia.presentation.view.functionalities.search

import com.example.iberia.domain.model.CharacterBusiness

fun CharacterBusiness.toViewEntity(): CharacterViewEntity =
    CharacterViewEntity(id, name, species, imageUrl)
