package com.luscii.rickandmorty.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.luscii.rickandmorty.domain.model.Character
import com.luscii.rickandmorty.domain.model.CharacterStatus

@Entity(tableName = "characters")
internal data class CharacterEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val originName: String,
    val imageUrl: String,
    val episodeCount: Int,
)

internal fun CharacterEntity.toDomain() = Character(
    id = id,
    name = name,
    status = parseStatus(status),
    species = species,
    originName = originName,
    imageUrl = imageUrl,
    episodeCount = episodeCount,
)

private fun parseStatus(text: String): CharacterStatus =
    when (text.lowercase()) {
        "alive" -> CharacterStatus.ALIVE
        "dead" -> CharacterStatus.DEAD
        else -> CharacterStatus.UNKNOWN
    }
