package com.example.mindtrackapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.mindtrackapp.data.AppRepository
import com.example.mindtrackapp.data.PreferencesManager

class MindTrackViewModelFactory(
    private val repo: AppRepository,
    private val preferencesManager: PreferencesManager
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MindTrackViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MindTrackViewModel(repo, preferencesManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}