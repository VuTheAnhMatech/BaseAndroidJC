package com.vutheanh.baseandroid.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.vutheanh.baseandroid.domain.model.HomePost

@Entity(tableName = "home_posts")
data class HomePostEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val body: String
) {
    fun toDomain() = HomePost(id = id, title = title, body = body)

    companion object {
        fun fromDomain(post: HomePost) = HomePostEntity(post.id, post.title, post.body)
    }
}
