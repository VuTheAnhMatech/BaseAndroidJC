package com.vutheanh.baseandroid.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vutheanh.baseandroid.data.repository.PreviewHomePostRepository
import com.vutheanh.baseandroid.domain.model.HomePost
import com.vutheanh.baseandroid.domain.usecase.LoadHomePostsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Content(val posts: List<HomePost>) : HomeUiState
    data class Error(val message: String) : HomeUiState
}

class HomeViewModel(
    private val loadHomePosts: LoadHomePostsUseCase =
        LoadHomePostsUseCase(PreviewHomePostRepository())
) : ViewModel() {
    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        reload()
    }

    fun reload() {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading
            runCatching { loadHomePosts() }
                .onSuccess { _uiState.value = HomeUiState.Content(it) }
                .onFailure { _uiState.value = HomeUiState.Error("Unable to load posts") }
        }
    }
}
