package me.manulorenzo.rickandmorty.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
internal abstract class EpisodeDao {
    @Query("SELECT * FROM episodes ORDER BY id")
    abstract fun observeAll(): Flow<List<EpisodeEntity>>

    @Query("SELECT * FROM episodes WHERE id = :id")
    abstract fun observe(id: Int): Flow<EpisodeEntity?>

    @Transaction
    open suspend fun replaceAll(episodes: List<EpisodeEntity>) {
        deleteAll()
        insertAll(episodes)
    }

    @Query("DELETE FROM episodes")
    protected abstract suspend fun deleteAll()

    @Insert
    protected abstract suspend fun insertAll(episodes: List<EpisodeEntity>)
}
