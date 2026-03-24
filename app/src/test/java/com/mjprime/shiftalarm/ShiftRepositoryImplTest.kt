package com.mjprime.shiftalarm

import com.mjprime.shiftalarm.data.ShiftRepositoryImpl
import com.mjprime.shiftalarm.data.local.AlarmDao
import com.mjprime.shiftalarm.data.local.ProfileDao
import com.mjprime.shiftalarm.data.local.ScheduleDao
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test

class ShiftRepositoryImplTest {
    private val profileDao = mockk<ProfileDao>(relaxed = true)
    private val alarmDao = mockk<AlarmDao>(relaxed = true)
    private val scheduleDao = mockk<ScheduleDao>(relaxed = true)

    @Test
    fun `createProfile fails at free limit`() = runTest {
        coEvery { profileDao.countProfiles() } returns 2
        val repo = ShiftRepositoryImpl(profileDao, alarmDao, scheduleDao, isPro = { false })
        val result = repo.createProfile("Third")
        assertTrue(result.isFailure)
    }

    @Test
    fun `createProfile succeeds for pro`() = runTest {
        coEvery { profileDao.countProfiles() } returns 50
        coEvery { profileDao.insertProfile(any()) } returns 51L
        val repo = ShiftRepositoryImpl(profileDao, alarmDao, scheduleDao, isPro = { true })
        assertTrue(repo.createProfile("Any").isSuccess)
    }

    @Test
    fun `activate delegates to dao`() = runTest {
        val repo = ShiftRepositoryImpl(profileDao, alarmDao, scheduleDao)
        repo.activateProfile(3L)
        coVerify { profileDao.activateProfile(3L) }
    }
}
