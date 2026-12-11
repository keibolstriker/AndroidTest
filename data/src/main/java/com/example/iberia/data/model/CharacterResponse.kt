package com.example.iberia.data.model

import androidx.annotation.Keep

@Keep
data class CharacterResponse(val id: Int, val name: String, val species: String, val image: String? = null)
