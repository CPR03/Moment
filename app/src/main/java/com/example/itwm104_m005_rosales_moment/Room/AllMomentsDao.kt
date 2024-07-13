package com.example.itwm104_m005_rosales_moment.Room

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface AllMomentsDao {

  @Upsert suspend fun upsertAllMoments(allMomentsEntity: AllMomentsEntity)

  @Query("Delete FROM allmomentsentity where id = :id") suspend fun deleteAllMoments(id: kotlin.String)

  @Query("SELECT * FROM allmomentsentity WHERE userId = :userId ORDER BY id DESC")
  fun getAllMoments(userId: String): Flow<List<AllMomentsEntity>>

  @Query("SELECT * FROM allmomentsentity WHERE id = :id")
  suspend fun getMomentById(id: kotlin.String): AllMomentsEntity

  @Query("SELECT * FROM allmomentsentity WHERE needsSync = :needsSync AND userId = :userId")
  suspend fun getMomentNeedsSync(needsSync: Boolean, userId: String): List<AllMomentsEntity>

  @Query("SELECT * FROM allmomentsentity WHERE markForDeletion = :markedForDeletion")
  suspend fun getMomentMarkedForDeletion(markedForDeletion: Boolean): List<AllMomentsEntity>

}
