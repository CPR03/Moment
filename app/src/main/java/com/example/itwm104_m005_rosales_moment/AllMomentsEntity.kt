package com.example.itwm104_m005_rosales_moment

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity
data class AllMomentsEntity(
    val uri: String,
    val title: String,
    val description: String,
    val timestamp: Date = Date(),
    @PrimaryKey(autoGenerate = true)
    val id: Int? = 0,
)
