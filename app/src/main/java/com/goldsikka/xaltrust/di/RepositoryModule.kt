package com.goldsikka.xaltrust.di

import com.goldsikka.xaltrust.data.repository.auth.AuthRepositoryImpl
import com.goldsikka.xaltrust.data.repository.home.PriceDiscoveryRepositoryImpl
import com.goldsikka.xaltrust.data.repository.home.PrimeLocalitiesRepositoryImpl
import com.goldsikka.xaltrust.data.repository.home.PropertyFormRepositoryImpl
import com.goldsikka.xaltrust.ui.auth.repository.AuthRepository
import com.goldsikka.xaltrust.ui.home.repository.PriceDiscoveryRepository
import com.goldsikka.xaltrust.ui.home.repository.PrimeLocalitiesRepository
import com.goldsikka.xaltrust.ui.home.repository.PropertyFormRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun providesAuthRepository(
        authRepositoryImp: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    abstract fun providesPropertyFormRepository(
        propertyFormRepositoryImpl: PropertyFormRepositoryImpl
    ): PropertyFormRepository

    @Binds
    abstract fun providesPriceDiscoveryRepository(
        priceDiscoveryRepositoryImpl: PriceDiscoveryRepositoryImpl
    ): PriceDiscoveryRepository

    @Binds
    abstract fun providesPrimeLocalitiesRepository(
        primeLocalitiesRepositoryImpl: PrimeLocalitiesRepositoryImpl
    ): PrimeLocalitiesRepository


}