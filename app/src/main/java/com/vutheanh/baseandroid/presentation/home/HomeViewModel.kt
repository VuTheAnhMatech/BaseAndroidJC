package com.vutheanh.baseandroid.presentation.home

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vutheanh.baseandroid.domain.model.HomePost
import com.vutheanh.baseandroid.domain.usecase.LoadHomePostsUseCase
import com.vutheanh.baseandroid.presentation.common.toMessageRes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Content(val posts: List<HomePost>, val isFromCache: Boolean) : HomeUiState
    data class Error(@StringRes val messageRes: Int) : HomeUiState
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val loadHomePosts: LoadHomePostsUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    private var loadJob: Job? = null

    init {
        reload()
    }

    fun reload() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = HomeUiState.Loading
            try {
                val result = loadHomePosts()
                _uiState.value = HomeUiState.Content(result.posts, result.isFromCache)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Throwable) {
                _uiState.value = HomeUiState.Error(error.toMessageRes())
            }
        }
    }
}
