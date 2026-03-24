package com.mjprime.shiftalarm.data

import com.mjprime.shiftalarm.data.local.AlarmDao
import com.mjprime.shiftalarm.data.local.AlarmEntity
import com.mjprime.shiftalarm.data.local.ProfileDao
import com.mjprime.shiftalarm.data.local.ProfileEntity
import com.mjprime.shiftalarm.data.local.ScheduleDao
import com.mjprime.shiftalarm.data.local.ScheduleEntity
import com.mjprime.shiftalarm.domain.Profile
import com.mjprime.shiftalarm.domain.ShiftRepository
import com.mjprime.shiftalarm.domain.WeekDay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ShiftRepositoryImpl(
    private val profileDao: ProfileDao,
    private val alarmDao: AlarmDao,
    private val scheduleDao: ScheduleDao,
    private val isPro: () -> Boolean = { false }
) : ShiftRepository {
    override fun observeProfiles(): Flow<List<Profile>> = profileDao.observeProfiles().map { list ->
        list.map { Profile(id = it.id, name = it.name, active = it.active) }
    }

    override suspend fun createProfile(name: String): Result<Long> {
        val count = profileDao.countProfiles()
        if (!isPro() && count >= 2) return Result.failure(IllegalStateException("Free tier limit reached. Upgrade to Pro ($2.99 one-time)."))
        return Result.success(profileDao.insertProfile(ProfileEntity(name = name)))
    }

    override suspend fun activateProfile(id: Long) = profileDao.activateProfile(id)

    override suspend fun addAlarm(profileId: Long, hour: Int, minute: Int) {
        alarmDao.upsert(AlarmEntity(profileId = profileId, hour = hour, minute = minute))
    }

    override suspend fun updateSchedule(day: WeekDay, profileId: Long) {
        scheduleDao.upsert(ScheduleEntity(day = day.name, profileId = profileId))
    }
}
