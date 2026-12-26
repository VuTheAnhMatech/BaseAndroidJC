package com.vutheanh.baseandroid.data.repository

import com.vutheanh.baseandroid.domain.model.HomePost
import com.vutheanh.baseandroid.domain.repository.HomePostRepository

class PreviewHomePostRepository : HomePostRepository {
    override suspend fun fetchPosts(): List<HomePost> = emptyList()
}
