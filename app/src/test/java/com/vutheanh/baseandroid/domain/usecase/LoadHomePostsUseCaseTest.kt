package com.vutheanh.baseandroid.domain.usecase

import com.vutheanh.baseandroid.domain.model.HomePost
import com.vutheanh.baseandroid.domain.repository.HomePostRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class LoadHomePostsUseCaseTest {
    @Test
    fun removesBlankTitlesAndDuplicateIdsPreservingOrder() = runBlocking {
        val useCase = LoadHomePostsUseCase(object : HomePostRepository {
            override suspend fun fetchPosts() = listOf(
                HomePost(2, "Second", "body"),
                HomePost(1, "", "ignored"),
                HomePost(2, "Duplicate", "ignored"),
                HomePost(3, "Third", "body")
            )
        })

        assertEquals(listOf(2, 3), useCase().map(HomePost::id))
    }
}
