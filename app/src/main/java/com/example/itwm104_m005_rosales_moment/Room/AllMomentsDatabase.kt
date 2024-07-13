package com.example.itwm104_m005_rosales_moment.Room

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [AllMomentsEntity::class], version = 14)
@TypeConverters(Converters::class)
abstract class AllMomentsDatabase : RoomDatabase() {

  companion object {
    const val NAME = "all_moments_database"
  }

  abstract fun getAllMomentsDao(): AllMomentsDao
}
