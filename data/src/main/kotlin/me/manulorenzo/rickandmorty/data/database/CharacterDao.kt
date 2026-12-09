package me.manulorenzo.rickandmorty.data.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
internal interface CharacterDao {
    @Query("SELECT * FROM characters WHERE id = :id")
    fun observe(id: Int): Flow<CharacterEntity?>

    @Upsert
    suspend fun upsert(character: CharacterEntity)
}
