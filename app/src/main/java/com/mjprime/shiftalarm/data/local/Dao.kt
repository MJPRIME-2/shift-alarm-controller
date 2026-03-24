package com.mjprime.shiftalarm.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM profiles")
    fun observeProfiles(): Flow<List<ProfileEntity>>

    @Insert
    suspend fun insertProfile(profile: ProfileEntity): Long

    @Query("UPDATE profiles SET active = CASE WHEN id = :profileId THEN 1 ELSE 0 END")
    suspend fun activateProfile(profileId: Long)

    @Query("SELECT COUNT(*) FROM profiles")
    suspend fun countProfiles(): Int
}

@Dao
interface ScheduleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ScheduleEntity)
}

@Dao
interface AlarmDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: AlarmEntity)

    @Query("SELECT * FROM alarms WHERE profileId = :profileId")
    suspend fun forProfile(profileId: Long): List<AlarmEntity>
}
