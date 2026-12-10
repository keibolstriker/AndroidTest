package com.example.iberia.data.repository

import com.example.iberia.data.datasource.CharacterRemoteDataSource
import com.example.iberia.data.model.CharacterPageResponse
import com.example.iberia.data.model.CharacterResponse
import com.example.iberia.data.model.CharacterDetailResponse
import com.example.iberia.data.model.CharacterOriginResponse
import com.example.iberia.data.network.CharacterService
import com.example.iberia.domain.model.CharacterDetailBusiness
import com.example.iberia.domain.model.CharacterDetailResult
import com.example.iberia.domain.model.SearchResult
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class CharacterRepositoryImplTest {
    @Test
    fun loadsDetailByIdAndMapsOrigin() = runTest {
        val service = FakeService { page("Rick") }
        val result = repository(service).getCharacter(2)

        assertEquals(
            CharacterDetailResult.Success(CharacterDetailBusiness(2, "Morty Smith", "Alive", "Human", "Earth")),
            result,
        )
        assertEquals(2, service.lastDetailId)
    }

    @Test
    fun returnsDetailNetworkError() = runTest {
        val service = FakeService { page("Rick") }
        service.detailHandler = { throw IOException("offline") }

        assertEquals(CharacterDetailResult.NetworkError, repository(service).getCharacter(2))
    }

    @Test
    fun propagatesDetailCancellation() = runTest {
        val service = FakeService { page("Rick") }
        service.detailHandler = { throw CancellationException("cancelled") }

        try {
            repository(service).getCharacter(2)
            fail("Expected cancellation")
        } catch (_: CancellationException) {
        }
    }

    @Test
    fun usesCachedResponseWithinThreeMinutes() = runTest {
        val service = FakeService { page("Rick") }
        val repository = repository(service)

        val first = repository.searchCharacters(" Rick ")
        val second = repository.searchCharacters("Rick")

        assertEquals(first, second)
        assertEquals(1, service.calls)
    }

    @Test
    fun refreshesExpiredResponse() = runTest {
        val clock = FakeTimeSource()
        val service = FakeService { page("Rick $calls") }
        val repository = repository(service, clock)

        repository.searchCharacters("Rick")
        clock.millis = 180_000L
        val result = repository.searchCharacters("Rick") as SearchResult.Success

        assertEquals("Rick 2", result.characters.single().name)
        assertEquals(2, service.calls)
    }

    @Test
    fun keepsQueriesSeparate() = runTest {
        val service = FakeService { page(it) }
        val repository = repository(service)

        repository.searchCharacters("Rick")
        repository.searchCharacters("Morty")
        repository.searchCharacters("Rick")

        assertEquals(2, service.calls)
    }

    @Test
    fun doesNotCacheNetworkError() = runTest {
        val service = FakeService { throw IOException("offline") }
        val repository = repository(service)

        assertEquals(SearchResult.NetworkError, repository.searchCharacters("Rick"))
        service.handler = { page("Rick") }
        assertEquals(1, (repository.searchCharacters("Rick") as SearchResult.Success).characters.size)
        assertEquals(2, service.calls)
    }

    @Test
    fun treatsNotFoundAsEmptyResults() = runTest {
        val service = FakeService { throw HttpException(Response.error<Any>(404, "{}".toResponseBody())) }
        val repository = repository(service)

        assertEquals(SearchResult.Success(emptyList()), repository.searchCharacters("Nobody"))
        assertEquals(SearchResult.Success(emptyList()), repository.searchCharacters("Nobody"))
        assertEquals(1, service.calls)
    }

    @Test
    fun propagatesCancellation() = runTest {
        val service = FakeService { throw CancellationException("cancelled") }
        val repository = repository(service)

        try {
            repository.searchCharacters("Rick")
            fail("Expected cancellation")
        } catch (_: CancellationException) {
        }
    }

    private fun repository(service: FakeService, clock: FakeTimeSource = FakeTimeSource()) =
        CharacterRepositoryImpl(CharacterRemoteDataSource(service), clock)

    private fun page(name: String) = CharacterPageResponse(listOf(CharacterResponse(1, name, "Human")))

    private class FakeTimeSource(var millis: Long = 0L) : TimeSource {
        override fun elapsedRealtimeMillis(): Long = millis
    }

    private class FakeService(var handler: suspend FakeService.(String) -> CharacterPageResponse) : CharacterService {
        var calls = 0
        var lastDetailId: Int? = null
        var detailHandler: suspend (Int) -> CharacterDetailResponse = { id ->
            CharacterDetailResponse(id, "Morty Smith", "Alive", "Human", CharacterOriginResponse("Earth"))
        }

        override suspend fun searchCharacters(name: String): CharacterPageResponse {
            calls++
            return handler(name)
        }

        override suspend fun getCharacter(id: Int): CharacterDetailResponse {
            lastDetailId = id
            return detailHandler(id)
        }
    }
}
