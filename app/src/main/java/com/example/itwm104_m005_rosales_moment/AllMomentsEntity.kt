package com.example.itwm104_m005_rosales_moment

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class AllMomentsEntity(
    val uri: String,
    val title: String,
    val description: String,
    @PrimaryKey(autoGenerate = true)
    val id: Int? = 0,
)
