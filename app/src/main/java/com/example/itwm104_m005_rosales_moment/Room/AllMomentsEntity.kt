package com.example.itwm104_m005_rosales_moment.Room

import androidx.annotation.NonNull
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity
data class AllMomentsEntity(
    val uri: String = "",
    val title: String = "",
    val description: String = "",
    val timestamp: Date = Date(),
    @PrimaryKey @NonNull
    val id: String = "",
)
