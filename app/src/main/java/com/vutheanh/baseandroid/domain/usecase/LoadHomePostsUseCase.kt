package com.vutheanh.baseandroid.domain.usecase

import com.vutheanh.baseandroid.domain.model.HomePost
import com.vutheanh.baseandroid.domain.repository.HomePostRepository

class LoadHomePostsUseCase(
    private val repository: HomePostRepository
) {
    suspend operator fun invoke(): List<HomePost> {
        val seenIds = mutableSetOf<Int>()
        return repository.fetchPosts().filter { post ->
            post.title.isNotBlank() && seenIds.add(post.id)
        }
    }
}
