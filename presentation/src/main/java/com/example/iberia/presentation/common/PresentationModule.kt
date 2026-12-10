package com.example.iberia.presentation.common

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

@Module
@InstallIn(SingletonComponent::class)
object PresentationModule {
    @Provides
    @SearchDispatcher
    fun provideSearchDispatcher(): CoroutineDispatcher = Dispatchers.Default
}
