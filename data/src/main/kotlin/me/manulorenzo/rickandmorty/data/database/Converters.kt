package me.manulorenzo.rickandmorty.data.database

import androidx.room.TypeConverter
import java.time.LocalDate

internal class Converters {
    @TypeConverter
    fun fromLocalDate(date: LocalDate?): Long? = date?.toEpochDay()

    @TypeConverter
    fun toLocalDate(epochDay: Long?): LocalDate? = epochDay?.let(LocalDate::ofEpochDay)

    @TypeConverter
    fun fromIds(ids: List<Int>): String = ids.joinToString(",")

    @TypeConverter
    fun toIds(ids: String): List<Int> =
        if (ids.isEmpty()) emptyList() else ids.split(",").map(String::toInt)
}
