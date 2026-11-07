package com.example.madai.core.database.di

import android.content.Context
import androidx.room.Room
import com.example.madai.core.database.BreezeDatabase
import com.example.madai.core.database.dao.CityDao
import com.example.madai.core.database.dao.ForecastDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {
    @Provides
    @Singleton
    fun providesDatabase(@ApplicationContext context: Context): BreezeDatabase =
        Room.databaseBuilder(context, BreezeDatabase::class.java, "breeze-database").build()

    @Provides
    fun providesCityDao(database: BreezeDatabase): CityDao = database.cityDao()

    @Provides
    fun providesForecastDao(database: BreezeDatabase): ForecastDao = database.forecastDao()
}
