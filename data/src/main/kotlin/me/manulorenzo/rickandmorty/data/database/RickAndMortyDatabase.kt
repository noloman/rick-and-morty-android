package me.manulorenzo.rickandmorty.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [EpisodeEntity::class, CharacterEntity::class], version = 2)
@TypeConverters(Converters::class)
internal abstract class RickAndMortyDatabase : RoomDatabase() {
    abstract fun episodeDao(): EpisodeDao
    abstract fun characterDao(): CharacterDao
}
