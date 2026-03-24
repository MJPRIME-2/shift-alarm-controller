package com.mjprime.shiftalarm.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mjprime.shiftalarm.domain.Profile
import com.mjprime.shiftalarm.domain.ShiftRepository
import com.mjprime.shiftalarm.domain.WeekDay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MainUiState(
    val profiles: List<Profile> = emptyList(),
    val message: String? = null
)

class MainViewModel(private val repository: ShiftRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeProfiles().collect { _uiState.update { s -> s.copy(profiles = it) } }
        }
    }

    fun createProfile(name: String) = viewModelScope.launch {
        repository.createProfile(name).onFailure { _uiState.update { s -> s.copy(message = it.message) } }
    }

    fun activateProfile(id: Long) = viewModelScope.launch { repository.activateProfile(id) }

    fun addAlarm(profileId: Long, hour: Int, minute: Int) = viewModelScope.launch {
        repository.addAlarm(profileId, hour, minute)
    }

    fun schedule(day: WeekDay, profileId: Long) = viewModelScope.launch {
        repository.updateSchedule(day, profileId)
    }

    fun clearMessage() { _uiState.update { it.copy(message = null) } }
}
