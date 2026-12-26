package com.rumosoft.marvelapi.data.network

import com.rumosoft.libraryTests.FileReader
import com.rumosoft.libraryTests.TestCoroutineExtension
import com.rumosoft.marvelapi.data.network.apimodels.ComicDto
import com.rumosoft.marvelapi.data.network.apimodels.PaginationInfo
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

@ExtendWith(TestCoroutineExtension::class)
internal class ComicsNetworkImplIntegrationTest {
    private val mockWebServer = MockWebServer()
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(1, TimeUnit.SECONDS)
        .readTimeout(1, TimeUnit.SECONDS)
        .writeTimeout(1, TimeUnit.SECONDS)
        .build()

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    private lateinit var comicsNetwork: ComicsNetwork
    private val offset = 0
    private val limit = 20
    private val comicId = 123

    @BeforeEach
    fun setUp() {
        mockWebServer.start()
        val marvelService: MarvelService = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(MarvelService::class.java)
        comicsNetwork = ComicsNetworkImpl(marvelService)
    }

    @AfterEach
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `Successful response performing getComics returns Success`() =
        runTest {
            `given a response is returned when getComics gets called on the service`()
            val response = `when getComics gets called on the network`()

            `then the response should be of type Success`(response)
            `then there should be one element in the returned data`(response)
            `then the pagination info should describe a single page`(response)
            `then the request path should be the comics list path`()
        }

    @Test
    fun `Error performing getComics returns Error`() =
        runTest {
            `given an exception is thrown when getComics gets called on the service`()
            val response = `when getComics gets called on the network`()

            `then the response should be of type Error`(response)
        }

    @Test
    fun `Successful response performing comic fetch returns Success`() =
        runTest {
            `given a response is returned when searchComic gets called on the service`()
            val response = `when fetchComic gets called on the network`()

            `then the response should be of type Success`(response)
            `then the request path should be the comic details path`()
        }

    @Test
    fun `Error performing comic fetch returns Error`() =
        runTest {
            `given an exception is thrown when searchComic gets called on the service`()
            val response = `when fetchComic gets called on the network`()

            `then the response should be of type Error`(response)
        }

    private fun `given a response is returned when getComics gets called on the service`() {
        FileReader.readFile("search_comics.json")?.also {
            mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(it))
        }
    }

    private fun `given a response is returned when searchComic gets called on the service`() {
        FileReader.readFile("search_comic.json")?.also {
            mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(it))
        }
    }

    private fun `given an exception is thrown when getComics gets called on the service`() {
        mockWebServer.enqueue(MockResponse().setResponseCode(500))
    }

    private fun `given an exception is thrown when searchComic gets called on the service`() {
        mockWebServer.enqueue(MockResponse().setResponseCode(500))
    }

    private suspend fun `when getComics gets called on the network`(): Result<ComicsResult> {
        return comicsNetwork.getComics(offset, limit)
    }

    private suspend fun `when fetchComic gets called on the network`(): Result<ComicDto> {
        return comicsNetwork.fetchComic(comicId)
    }

    private fun <T> `then the response should be of type Success`(response: Result<T>) {
        Assertions.assertTrue(response.isSuccess)
    }

    private fun `then there should be one element in the returned data`(response: Result<ComicsResult>) {
        `then the response should be of type Success`(response)
        assertEquals(Result.success(1), response.map { it.comics!!.size })
    }

    private fun <T> `then the response should be of type Error`(response: Result<T>) {
        Assertions.assertTrue(response.isFailure)
    }

    private fun `then the pagination info should describe a single page`(response: Result<ComicsResult>) {
        assertEquals(
            PaginationInfo(current = 1, total = 1, hasMorePages = false),
            response.getOrThrow().paginationInfo,
        )
    }

    private fun `then the request path should be the comics list path`() {
        assertEquals(
            "/v1/public/comics?offset=$offset&limit=$limit",
            mockWebServer.takeRequest(2, TimeUnit.SECONDS)?.path,
        )
    }

    private fun `then the request path should be the comic details path`() {
        assertEquals(
            "/v1/public/comics/$comicId",
            mockWebServer.takeRequest(2, TimeUnit.SECONDS)?.path,
        )
    }
}
