package com.batakantonio.moviepedia

import com.batakantonio.moviepedia.data.remote.api.MovieApiService
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import io.ktor.utils.io.ByteReadChannel
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.jupiter.api.assertNotNull
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails

class MovieApiServiceTest {

    @Test
    fun fetchMovies_returns_valid_data_on_success() = runTest {
        val mockJson = """
            { 
                "page": 1,
                "results": [
                { "id": 550, "title": "Fight Club" },
                { "id": 27025, "title": "Inception" }
            ],
            "total_pages": 100,
            "total_results": 2000
            }
        """.trimIndent()

        val mockEngine = MockEngine { request ->
            respond(
                content = ByteReadChannel(mockJson),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }

        val httpClient = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                })
            }
        }

        val service = MovieApiService(httpClient)

        val response = service.fetchMoreLikeThisMovies(1)

        val results = response.results

        assertNotNull(results)

        assertEquals(1, response.page)
        assertEquals(2, response.results.size)
        assertEquals("Fight Club", response.results.first()?.title)


        val secondMovie = results[1]

        assertNotNull(secondMovie)
        assertEquals(27025, secondMovie.id)
        assertEquals("Inception", secondMovie.title)
    }


    @Test
    fun fetchMovies_throws_exception_on_500_error() = runTest {
        val mockEngine = MockEngine {
            respond(
                content = "Internal Server Error",
                status = HttpStatusCode.InternalServerError
            )
        }

        val client = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json()
            }
        }

        val service = MovieApiService(client)

        assertFails {
            service.fetchMoreLikeThisMovies(1)
        }
    }

    @Test
    fun search_query_sends_correct_query_parameter_and_return_results() = runTest {
        var capturedQuery = ""
        val mockSearchJson = """
            {
                "page": 1,
                "results": [{ "id": 1, "title": "Lord of the Rings"}],
                "total_pages": 1,
                "total_results": 1
            }
        """.trimIndent()


        val mockEngine = MockEngine { request ->
            capturedQuery = request.url.parameters["query"] ?: ""

            respond(
                content = ByteReadChannel(mockSearchJson),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }

        val httpClient = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                })
            }
        }

        val service = MovieApiService(httpClient)

        val result = service.search("Lord of the Rings")

        // Verify the URL parameter was correct
        assertEquals("Lord of the Rings", capturedQuery)

        assertEquals(1, result.results?.size)
        assertEquals("Lord of the Rings", result.results?.first()?.title)
    }


    @Test
    fun search_with_empty_query_returns_error_status() = runTest {
        val mockEngine = MockEngine {
            respond(
                content = """{"status_message": "query must be provided"}""",
                status = HttpStatusCode.UnprocessableEntity
            )
        }
        val httpClient = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json()
            }
        }

        val service = MovieApiService(httpClient)

        assertFails {
            service.search("")
        }
    }


}