package com.mymock.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [SavedLocationEntity::class, MockHistoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MyMockDatabase : RoomDatabase() {
    abstract fun savedLocationDao(): SavedLocationDao
    abstract fun mockHistoryDao(): MockHistoryDao
}
