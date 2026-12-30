package com.vutheanh.baseandroid.presentation.postdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.vutheanh.baseandroid.domain.model.HomePost
import com.vutheanh.baseandroid.domain.usecase.GetHomePostUseCase
import com.vutheanh.baseandroid.presentation.common.BaseViewModel
import com.vutheanh.baseandroid.presentation.navigation.PostDetailRoute
import kotlinx.coroutines.launch

sealed interface PostDetailUiState {
    data object Loading : PostDetailUiState
    data class Content(val post: HomePost) : PostDetailUiState
    data object NotFound : PostDetailUiState
}

class PostDetailViewModel(
    savedStateHandle: SavedStateHandle,
    getPost: GetHomePostUseCase
) : BaseViewModel<PostDetailUiState, Nothing>(PostDetailUiState.Loading) {
    init {
        val postId = savedStateHandle.toRoute<PostDetailRoute>().postId
        viewModelScope.launch {
            val post = getPost(postId)
            setState { if (post != null) PostDetailUiState.Content(post) else PostDetailUiState.NotFound }
        }
    }
}
