package com.batakantonio.moviepedia

import com.batakantonio.moviepedia.data.movie_detail.api.MovieDetailApiService
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.Parameters
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import io.ktor.utils.io.ByteReadChannel
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertTrue

class MovieDetailApiServiceTest {

    @Test
    fun fetchActorsDetails_hits_correct_path_and_returns_ActorDTO() = runTest {
        var capturedPath = ""
        val mockActorId = 12345
        val fakeActorJson = """
            {
                "id": 12345,
                "biography": "Bryan Cranston is an american actor..."
            }
        """.trimIndent()

        val mockEngine = MockEngine { request ->
            capturedPath = request.url.encodedPath

            respond(
                content = ByteReadChannel(fakeActorJson),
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

        val service = MovieDetailApiService(httpClient)

        val result = service.fetchActorDetails(mockActorId)

        assertTrue(capturedPath.contains(mockActorId.toString()))

        assertEquals(12345, result.actorId)
        assertEquals("Bryan Cranston is an american actor...", result.biography)

    }


    @Test
    fun fetchActorDetails_throws_exception_when_actor_is_not_found() = runTest {
        val mockEngine = MockEngine {
            respond(
                content = """{"status_message": "The resource you requested could not be found."}""",
                status = HttpStatusCode.NotFound
            )
        }

        val httpClient = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json()
            }
        }

        val service = MovieDetailApiService(httpClient)

        assertFails {
            service.fetchActorDetails(12345)
        }
    }

    @Test
    fun fetchDetail_appends_credits_and_reviews_parameters() = runTest {
        var capturedParams: Parameters? = null

        val mockEngine = MockEngine { request ->
            capturedParams = request.url.parameters
            respond(
                content = """{"id": 1}""",
                status = HttpStatusCode.OK,
                headersOf(HttpHeaders.ContentType, "application/json")
            )
        }

        val httpClient = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json()
            }
        }

        val service = MovieDetailApiService(httpClient)

        service.fetchDetail(1, false)

        assertEquals("credits,reviews", capturedParams?.get("append_to_response"))
    }
}