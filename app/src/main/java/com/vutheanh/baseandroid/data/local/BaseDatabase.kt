package com.vutheanh.baseandroid.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [HomePostEntity::class], version = 2, exportSchema = true)
abstract class BaseDatabase : RoomDatabase() {
    abstract fun homePostDao(): HomePostDao
}
