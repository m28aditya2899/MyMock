package com.mymock.app.di

import android.content.Context
import androidx.room.Room
import com.mymock.app.data.local.MockHistoryDao
import com.mymock.app.data.local.MyMockDatabase
import com.mymock.app.data.local.SavedLocationDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MyMockDatabase {
        return Room.databaseBuilder(
            context,
            MyMockDatabase::class.java,
            "mymock.db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideSavedLocationDao(db: MyMockDatabase): SavedLocationDao = db.savedLocationDao()

    @Provides
    fun provideMockHistoryDao(db: MyMockDatabase): MockHistoryDao = db.mockHistoryDao()
}
