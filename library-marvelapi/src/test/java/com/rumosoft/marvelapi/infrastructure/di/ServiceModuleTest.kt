package com.rumosoft.marvelapi.infrastructure.di

import com.rumosoft.marvelapi.data.network.MarvelService
import com.rumosoft.marvelapi.data.network.apimodels.ComicDto
import com.rumosoft.marvelapi.data.network.apimodels.ComicsDto
import com.rumosoft.marvelapi.data.network.apimodels.HeroDto
import com.rumosoft.marvelapi.data.network.apimodels.ImageDto
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** Parses responses with the service built by [ServiceModule], so the production Json is used. */
internal class ServiceModuleTest {
    @Test
    fun `Hero with missing optional keys is parsed with null values`() =
        runTest {
            val service = serviceReturning("""{"data":{"results":[{"id":1,"thumbnail":{},"comics":{}}]}}""")

            val heroes = service.getHeroes().data?.results

            assertEquals(
                listOf(
                    HeroDto(
                        id = 1,
                        name = null,
                        thumbnail = ImageDto(path = null, extension = null),
                        comics = ComicsDto(available = null, returned = null),
                    ),
                ),
                heroes,
            )
        }

    @Test
    fun `Comic with missing optional keys is parsed with null values`() =
        runTest {
            val service = serviceReturning("""{"data":{"results":[{"id":1,"thumbnail":{}}]}}""")

            val comics = service.getComics().data?.results

            assertEquals(
                listOf(ComicDto(id = 1, title = null, thumbnail = ImageDto(path = null, extension = null))),
                comics,
            )
        }

    private fun serviceReturning(body: String): MarvelService {
        // Answers every request locally: nothing reaches the network.
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(body.toResponseBody())
                    .build()
            }
            .build()
        return ServiceModule.provideMarvelService(client)
    }
}
