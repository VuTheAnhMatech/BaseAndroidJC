package com.vutheanh.baseandroid.data.repository

import com.vutheanh.baseandroid.core.network.NetworkError
import com.vutheanh.baseandroid.data.local.HomePostDao
import com.vutheanh.baseandroid.data.local.HomePostEntity
import com.vutheanh.baseandroid.data.remote.HomePostApi
import com.vutheanh.baseandroid.domain.model.HomePost
import com.vutheanh.baseandroid.domain.model.HomePosts
import com.vutheanh.baseandroid.domain.repository.HomePostRepository
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class RoomHomePostRepository @Inject constructor(
    private val api: HomePostApi,
    private val dao: HomePostDao
) : HomePostRepository {
    override suspend fun fetchPosts(): HomePosts {
        return try {
            val remote = api.fetchPosts().map { HomePost(it.id, it.title, it.body) }
            dao.replaceAll(remote.mapIndexed { index, post -> HomePostEntity.fromDomain(post, index) })
            HomePosts(remote, isFromCache = false)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Throwable) {
            val cached = dao.getAll().map(HomePostEntity::toDomain)
            if (cached.isNotEmpty()) HomePosts(cached, isFromCache = true) else throw NetworkError.from(error)
        }
    }

    override suspend fun getPost(id: Int): HomePost? = dao.getById(id)?.toDomain()
}
