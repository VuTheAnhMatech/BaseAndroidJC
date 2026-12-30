package com.vutheanh.baseandroid.presentation.splash

import androidx.lifecycle.viewModelScope
import com.vutheanh.baseandroid.presentation.common.BaseViewModel
import kotlinx.coroutines.launch

data class SplashUiState(val isReady: Boolean = false)

/**
 * Owns app startup. The system splash screen stays visible until [SplashUiState.isReady].
 * Put startup work here (remote config, consent, session restore) and keep it short.
 */
class SplashViewModel : BaseViewModel<SplashUiState, Nothing>(SplashUiState()) {
    init {
        viewModelScope.launch {
            setState { copy(isReady = true) }
        }
    }
}
