package com.mjprime.shiftalarm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.mjprime.shiftalarm.domain.ShiftRepository
import com.mjprime.shiftalarm.ui.MainViewModel

class MainViewModelFactory(private val repository: ShiftRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
