package com.carlosjimz87.wandertrack.ui.screens.profile.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carlosjimz87.wandertrack.domain.models.profile.ProfileData
import com.carlosjimz87.wandertrack.domain.profile.usecase.GetProfileDataUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val getProfileDataUseCase: GetProfileDataUseCase
) : ViewModel() {

    var profileState by mutableStateOf(ProfileData())
        private set

    /**
     * True until the first profile response arrives, including the frame before LaunchedEffect starts
     * loading, so default zeros are never shown as data. Later reloads (e.g. after a configuration
     * change) keep the already loaded values on screen instead of flashing the skeleton again.
     */
    var isLoading by mutableStateOf(true)
        private set

    private var loadJob: Job? = null

    fun loadProfile() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val profile = getProfileDataUseCase.execute()
            ensureActive()
            profileState = profile
            isLoading = false
        }
    }
}
