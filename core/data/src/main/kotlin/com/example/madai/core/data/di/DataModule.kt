package com.example.madai.core.data.di

import com.example.madai.core.data.repository.CityRepository
import com.example.madai.core.data.repository.ForecastRepository
import com.example.madai.core.data.repository.OfflineFirstCityRepository
import com.example.madai.core.data.repository.OfflineFirstForecastRepository
import com.example.madai.core.data.repository.OfflineFirstUserDataRepository
import com.example.madai.core.data.repository.UserDataRepository
import com.example.madai.core.data.util.ConnectivityManagerNetworkMonitor
import com.example.madai.core.data.util.NetworkMonitor
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface DataModule {
    @Binds
    fun bindsCityRepository(impl: OfflineFirstCityRepository): CityRepository

    @Binds
    fun bindsForecastRepository(impl: OfflineFirstForecastRepository): ForecastRepository

    @Binds
    fun bindsUserDataRepository(impl: OfflineFirstUserDataRepository): UserDataRepository

    @Binds
    fun bindsNetworkMonitor(impl: ConnectivityManagerNetworkMonitor): NetworkMonitor
}
