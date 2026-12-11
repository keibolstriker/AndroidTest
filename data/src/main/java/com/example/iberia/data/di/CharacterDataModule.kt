package com.example.iberia.data.di

import com.example.iberia.data.network.CharacterService
import com.example.iberia.data.repository.CharacterRepositoryImpl
import com.example.iberia.data.repository.SystemTimeSource
import com.example.iberia.data.repository.TimeSource
import com.example.iberia.domain.repository.CharacterRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@Module
@InstallIn(SingletonComponent::class)
abstract class CharacterDataModule {
    @Binds
    abstract fun bindCharacterRepository(implementation: CharacterRepositoryImpl): CharacterRepository

    @Binds
    abstract fun bindTimeSource(implementation: SystemTimeSource): TimeSource

    companion object {
        private const val BASE_URL = "https://rickandmortyapi.com/api/"

        @Provides
        @Singleton
        fun provideCharacterService(): CharacterService = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CharacterService::class.java)
    }
}
