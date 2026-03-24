package com.mjprime.shiftalarm.domain

import kotlinx.coroutines.flow.Flow

interface ShiftRepository {
    fun observeProfiles(): Flow<List<Profile>>
    suspend fun createProfile(name: String): Result<Long>
    suspend fun activateProfile(id: Long)
    suspend fun addAlarm(profileId: Long, hour: Int, minute: Int)
    suspend fun updateSchedule(day: WeekDay, profileId: Long)
}
