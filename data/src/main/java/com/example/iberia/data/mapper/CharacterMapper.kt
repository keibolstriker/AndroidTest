package com.example.iberia.data.mapper

import com.example.iberia.data.model.CharacterResponse
import com.example.iberia.domain.model.CharacterBusiness

fun CharacterResponse.toBusiness(): CharacterBusiness = CharacterBusiness(id, name, species)
