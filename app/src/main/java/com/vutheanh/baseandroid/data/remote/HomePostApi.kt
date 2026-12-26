package com.vutheanh.baseandroid.data.remote

import retrofit2.http.GET

interface HomePostApi {
    @GET("posts")
    suspend fun fetchPosts(): List<HomePostDto>
}

data class HomePostDto(
    val id: Int,
    val title: String,
    val body: String
)
