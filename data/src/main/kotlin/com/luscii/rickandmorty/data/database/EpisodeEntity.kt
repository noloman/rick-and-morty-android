package com.luscii.rickandmorty.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "episodes")
internal data class EpisodeEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val airDate: LocalDate?,
    val code: String,
    val characterIds: List<Int>,
)
