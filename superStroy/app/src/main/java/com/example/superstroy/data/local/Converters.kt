package com.example.superstroy.data.local

import androidx.room.TypeConverter
import java.time.LocalDate
import java.time.LocalDateTime

/** TypeConverter для LocalDate и LocalDateTime в Room (хранит как String). */
class Converters {

    /** LocalDate → String для хранения в SQLite. */
    @TypeConverter
    fun fromTimestamp(value: String?): LocalDate? = value?.let { LocalDate.parse(it) }

    /** String → LocalDate при чтении из SQLite. */
    @TypeConverter
    fun dateToTimestamp(date: LocalDate?): String? = date?.toString()

    /** LocalDateTime → String для хранения в SQLite. */
    @TypeConverter
    fun fromDateTime(value: String?): LocalDateTime? = value?.let { LocalDateTime.parse(it) }

    /** String → LocalDateTime при чтении из SQLite. */
    @TypeConverter
    fun dateTimeToTimestamp(dateTime: LocalDateTime?): String? = dateTime?.toString()
}
