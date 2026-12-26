package com.vutheanh.baseandroid.domain.repository

import com.vutheanh.baseandroid.domain.model.HomePost

interface HomePostRepository {
    suspend fun fetchPosts(): List<HomePost>
}
