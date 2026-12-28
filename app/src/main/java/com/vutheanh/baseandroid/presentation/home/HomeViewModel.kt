package com.vutheanh.baseandroid.presentation.home

import androidx.annotation.StringRes
import androidx.lifecycle.viewModelScope
import com.vutheanh.baseandroid.R
import com.vutheanh.baseandroid.domain.model.HomePost
import com.vutheanh.baseandroid.domain.usecase.LoadHomePostsUseCase
import com.vutheanh.baseandroid.presentation.common.BaseViewModel
import com.vutheanh.baseandroid.presentation.common.toMessageRes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Content(
        val posts: List<HomePost>,
        val isFromCache: Boolean,
        val isRefreshing: Boolean = false
    ) : HomeUiState
    data class Error(@StringRes val messageRes: Int) : HomeUiState
}

sealed interface HomeEffect {
    data class ShowMessage(@StringRes val messageRes: Int) : HomeEffect
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val loadHomePosts: LoadHomePostsUseCase
) : BaseViewModel<HomeUiState, HomeEffect>(HomeUiState.Loading) {
    private var loadJob: Job? = null

    init {
        reload()
    }

    /** Loads full-screen on first open and retry; refreshes in place when content is shown. */
    fun reload() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val isRefresh = currentState is HomeUiState.Content
            setState { if (this is HomeUiState.Content) copy(isRefreshing = true) else HomeUiState.Loading }
            try {
                val result = loadHomePosts()
                setState { HomeUiState.Content(result.posts, result.isFromCache) }
                if (isRefresh && result.isFromCache) sendEffect(HomeEffect.ShowMessage(R.string.home_refresh_failed))
            } catch (error: CancellationException) {
                throw error
            } catch (error: Throwable) {
                if (isRefresh) {
                    setState { if (this is HomeUiState.Content) copy(isRefreshing = false) else this }
                    sendEffect(HomeEffect.ShowMessage(error.toMessageRes()))
                } else {
                    setState { HomeUiState.Error(error.toMessageRes()) }
                }
            }
        }
    }
}
