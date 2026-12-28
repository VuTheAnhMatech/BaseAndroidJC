package com.vutheanh.baseandroid.domain.repository

import com.vutheanh.baseandroid.domain.model.HomePosts

interface HomePostRepository {
    suspend fun fetchPosts(): HomePosts
}
