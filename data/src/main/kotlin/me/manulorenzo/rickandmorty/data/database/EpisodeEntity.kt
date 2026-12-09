package me.manulorenzo.rickandmorty.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import me.manulorenzo.rickandmorty.domain.model.Episode

@Entity(tableName = "episodes")
internal data class EpisodeEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val airDate: LocalDate?,
    val code: String,
    val characterIds: List<Int>,
)

internal fun EpisodeEntity.toDomain() = Episode(
    id = id,
    name = name,
    airDate = airDate,
    code = code,
    characterIds = characterIds,
)
