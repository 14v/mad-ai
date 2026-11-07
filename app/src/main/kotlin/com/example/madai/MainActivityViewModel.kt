package com.example.madai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.madai.core.data.repository.UserDataRepository
import com.example.madai.core.model.ThemeConfig
import com.example.madai.core.model.UserData
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class MainActivityViewModel @Inject constructor(userDataRepository: UserDataRepository) : ViewModel() {
    val uiState: StateFlow<MainActivityUiState> = userDataRepository.userData
        .map(MainActivityUiState::Success)
        .stateIn(
            scope = viewModelScope,
            // Survive configuration changes without restarting the upstream flow.
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
            initialValue = MainActivityUiState.Loading,
        )
}

sealed interface MainActivityUiState {
    data object Loading : MainActivityUiState

    data class Success(val userData: UserData) : MainActivityUiState

    /** Keep the splash screen up until settings are loaded, so the theme doesn't flash. */
    fun shouldKeepSplashScreen() = this is Loading

    fun shouldUseDynamicColor(): Boolean = this is Success && userData.useDynamicColor

    fun shouldUseDarkTheme(isSystemDarkTheme: Boolean): Boolean = when (this) {
        Loading -> isSystemDarkTheme

        is Success -> when (userData.themeConfig) {
            ThemeConfig.FOLLOW_SYSTEM -> isSystemDarkTheme
            ThemeConfig.LIGHT -> false
            ThemeConfig.DARK -> true
        }
    }
}
