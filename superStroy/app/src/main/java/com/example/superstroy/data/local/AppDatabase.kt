package com.example.superstroy.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/** Room-база данных приложения.
 *
 * @return RoomDatabase
 * */
@Database(entities = [DefectEntity::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    /** Возвращает DAO для таблицы defects. */
    abstract fun defectDao(): DefectDao
}
