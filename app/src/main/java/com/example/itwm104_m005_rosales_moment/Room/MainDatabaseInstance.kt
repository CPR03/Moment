package com.example.itwm104_m005_rosales_moment.Room

import android.app.Application
import androidx.room.Room

class MainDatabaseInstance : Application() {
  companion object {
    lateinit var allMomentsDB: AllMomentsDatabase
  }

  override fun onCreate() {
    super.onCreate()
    allMomentsDB = Room.databaseBuilder(
        applicationContext, AllMomentsDatabase::class.java, AllMomentsDatabase.NAME
    )
        .fallbackToDestructiveMigration()
        .build()
  }
}
