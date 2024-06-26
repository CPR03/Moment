package com.example.itwm104_m005_rosales_moment

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [AllMomentsEntity::class], version = 1)
abstract class AllMomentsDatabase : RoomDatabase() {

  companion object {
    const val NAME = "all_moments_database"
  }

  abstract fun getAllMomentsDao(): AllMomentsDao
}
