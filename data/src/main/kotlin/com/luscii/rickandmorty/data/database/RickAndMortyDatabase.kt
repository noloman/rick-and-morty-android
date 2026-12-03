package com.luscii.rickandmorty.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [EpisodeEntity::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
internal abstract class RickAndMortyDatabase : RoomDatabase() {
    abstract fun episodeDao(): EpisodeDao
}
