package com.vutheanh.baseandroid.domain.usecase

import com.vutheanh.baseandroid.domain.model.HomePosts
import com.vutheanh.baseandroid.domain.repository.HomePostRepository

class LoadHomePostsUseCase(
    private val repository: HomePostRepository
) {
    suspend operator fun invoke(): HomePosts {
        val result = repository.fetchPosts()
        val seenIds = mutableSetOf<Int>()
        return result.copy(
            posts = result.posts.filter { post ->
                post.title.isNotBlank() && seenIds.add(post.id)
            }
        )
    }
}
