package com.vutheanh.baseandroid.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface HomePostDao {
    @Query("SELECT * FROM home_posts ORDER BY id ASC")
    suspend fun getAll(): List<HomePostEntity>

    @Upsert
    suspend fun upsertAll(posts: List<HomePostEntity>)

    @Query("DELETE FROM home_posts")
    suspend fun clear()
}
