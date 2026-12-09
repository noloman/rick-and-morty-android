package me.manulorenzo.rickandmorty.domain.model

data class Character(
    val id: Int,
    val name: String,
    val status: CharacterStatus,
    val species: String,
    val originName: String,
    val imageUrl: String,
    val episodeCount: Int,
)
