package com.mjprime.shiftalarm

import com.mjprime.shiftalarm.domain.Profile
import com.mjprime.shiftalarm.domain.ShiftRepository
import com.mjprime.shiftalarm.domain.WeekDay
import com.mjprime.shiftalarm.ui.MainViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    @get:Rule
    val rule = MainDispatcherRule()

    private val repo = mockk<ShiftRepository>(relaxed = true)

    @Test
    fun `emits profiles from repository`() = runTest {
        every { repo.observeProfiles() } returns flowOf(listOf(Profile(id = 1, name = "Morning Shift")))
        val vm = MainViewModel(repo)
        assertEquals(1, vm.uiState.value.profiles.size)
    }

    @Test
    fun `sets message when create fails`() = runTest {
        every { repo.observeProfiles() } returns flowOf(emptyList())
        coEvery { repo.createProfile(any()) } returns Result.failure(IllegalStateException("Free tier limit reached. Upgrade to Pro ($2.99 one-time)."))
        val vm = MainViewModel(repo)
        vm.createProfile("Third")
        assertEquals("Free tier limit reached. Upgrade to Pro ($2.99 one-time).", vm.uiState.value.message)
    }

    @Test
    fun `schedule delegates to repository`() = runTest {
        every { repo.observeProfiles() } returns flowOf(emptyList())
        val vm = MainViewModel(repo)
        vm.schedule(WeekDay.FRI, 2L)
        coVerify { repo.updateSchedule(WeekDay.FRI, 2L) }
    }
}
