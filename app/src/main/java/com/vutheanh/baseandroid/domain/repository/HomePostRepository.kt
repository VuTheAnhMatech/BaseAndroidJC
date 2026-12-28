package com.vutheanh.baseandroid.domain.repository

import com.vutheanh.baseandroid.domain.model.HomePost
import com.vutheanh.baseandroid.domain.model.HomePosts

interface HomePostRepository {
    suspend fun fetchPosts(): HomePosts

    /** Returns a post from local storage, or null when it is not cached. */
    suspend fun getPost(id: Int): HomePost?
}
