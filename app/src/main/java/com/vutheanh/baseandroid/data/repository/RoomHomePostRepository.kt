package com.vutheanh.baseandroid.data.repository

import com.vutheanh.baseandroid.core.network.NetworkError
import com.vutheanh.baseandroid.data.local.HomePostDao
import com.vutheanh.baseandroid.data.local.HomePostEntity
import com.vutheanh.baseandroid.data.remote.HomePostApi
import com.vutheanh.baseandroid.domain.model.HomePost
import com.vutheanh.baseandroid.domain.repository.HomePostRepository
import javax.inject.Inject

class RoomHomePostRepository @Inject constructor(
    private val api: HomePostApi,
    private val dao: HomePostDao
) : HomePostRepository {
    override suspend fun fetchPosts(): List<HomePost> {
        return try {
            val remote = api.fetchPosts().map { HomePost(it.id, it.title, it.body) }
            dao.clear()
            dao.upsertAll(remote.map(HomePostEntity::fromDomain))
            remote
        } catch (error: Throwable) {
            val cached = dao.getAll().map(HomePostEntity::toDomain)
            if (cached.isNotEmpty()) cached else throw NetworkError.from(error)
        }
    }
}
