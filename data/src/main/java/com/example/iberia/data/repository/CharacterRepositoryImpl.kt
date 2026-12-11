package com.example.iberia.data.repository

import com.example.iberia.data.datasource.CharacterRemoteDataSource
import com.example.iberia.data.mapper.toBusiness
import com.example.iberia.data.mapper.toDetailBusiness
import com.example.iberia.domain.model.CharacterBusiness
import com.example.iberia.domain.model.CharacterDetailBusiness
import com.example.iberia.domain.model.CharacterDetailResult
import com.example.iberia.domain.model.SearchResult
import com.example.iberia.domain.repository.CharacterRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException

@Singleton
class CharacterRepositoryImpl @Inject constructor(
    private val remote: CharacterRemoteDataSource,
    private val timeSource: TimeSource,
) : CharacterRepository {
    private val mutex = Mutex()
    private val cache = mutableMapOf<String, CacheEntry>()
    private val detailMutex = Mutex()
    private val detailCache = mutableMapOf<Int, DetailCacheEntry>()

    override suspend fun searchCharacters(query: String): SearchResult = mutex.withLock {

        val key = query.trim()

        if (key.isEmpty()) return@withLock SearchResult.Success(emptyList())

        val now = timeSource.elapsedRealtimeMillis()

        cache[key]?.takeIf { now - it.createdAtMillis < CACHE_DURATION_MILLIS }?.let {

            return@withLock SearchResult.Success(it.characters)
        }

        try {
            val characters = remote.searchCharacters(key).results.map { it.toBusiness() }

            cache[key] = CacheEntry(characters, timeSource.elapsedRealtimeMillis())

            SearchResult.Success(characters)
        } catch (error: CancellationException) {
            throw error

        } catch (error: HttpException) {

            if (error.code() == NOT_FOUND) {
                cache[key] = CacheEntry(emptyList(), timeSource.elapsedRealtimeMillis())
                SearchResult.Success(emptyList())

            } else {
                SearchResult.Failure(error.toString())
            }

        } catch (error: Exception) {
            SearchResult.Failure(error.toString())
        }
    }

    override suspend fun getCharacter(id: Int): CharacterDetailResult = detailMutex.withLock {

        val now = timeSource.elapsedRealtimeMillis()

        detailCache[id]?.takeIf { now - it.createdAtMillis < CACHE_DURATION_MILLIS }?.let {
            return@withLock CharacterDetailResult.Success(it.character)
        }

        try {

            val character = remote.getCharacter(id).toDetailBusiness()
            detailCache[id] = DetailCacheEntry(character, timeSource.elapsedRealtimeMillis())

            CharacterDetailResult.Success(character)

        } catch (error: CancellationException) {
            throw error

        } catch (error: Exception) {
            CharacterDetailResult.Failure(error.toString())
        }
    }

    private data class CacheEntry(val characters: List<CharacterBusiness>, val createdAtMillis: Long)
    private data class DetailCacheEntry(val character: CharacterDetailBusiness, val createdAtMillis: Long)

    private companion object {
        const val CACHE_DURATION_MILLIS = 3 * 60 * 1000L
        const val NOT_FOUND = 404
    }
}
