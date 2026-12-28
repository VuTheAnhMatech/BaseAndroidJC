package com.vutheanh.baseandroid.domain.usecase

import com.vutheanh.baseandroid.domain.model.HomePost
import com.vutheanh.baseandroid.domain.repository.HomePostRepository

class GetHomePostUseCase(
    private val repository: HomePostRepository
) {
    suspend operator fun invoke(id: Int): HomePost? = repository.getPost(id)
}
