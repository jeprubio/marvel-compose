package com.rumosoft.marvelapi.data.network

import com.rumosoft.libraryTests.TestCoroutineExtension
import com.rumosoft.marvelapi.data.network.apimodels.ComicDataContainer
import com.rumosoft.marvelapi.data.network.apimodels.ComicDto
import com.rumosoft.marvelapi.data.network.apimodels.ComicResults
import com.rumosoft.marvelapi.data.network.apimodels.HeroDto
import com.rumosoft.marvelapi.data.network.apimodels.HeroResults
import com.rumosoft.marvelapi.data.network.apimodels.ImageDto
import com.rumosoft.marvelapi.data.network.apimodels.SearchData
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(TestCoroutineExtension::class)
internal class CharactersNetworkImplTest {
    @MockK
    private lateinit var marvelService: MarvelService
    private val charactersNetwork: CharactersNetwork
    private val comicId = 1
    private val heroId = 42L
    private val offset = 0
    private val limit = 20
    private val serviceException = Exception("Service error")

    init {
        MockKAnnotations.init(this)
        charactersNetwork = CharactersNetworkImpl(marvelService)
    }

    @Test
    fun `Successful response performing getHeroes returns Success`() =
        runTest {
            `given a response is returned when getHeroes gets called on the service`()

            val response = `when getHeroes gets called on the network`()

            `then the response should be of type Success`(response)
            `then there should be one element in the returned data`(response)
        }

    @Test
    fun `Response without data performing getHeroes returns Error`() =
        runTest {
            `given a response with no data is returned when getHeroes gets called on the service`()

            val response = `when getHeroes gets called on the network`()

            `then the response should be of type Error`(response)
        }

    @Test
    fun `Error performing getHeroes returns Error`() =
        runTest {
            `given an exception is thrown when getHeroes gets called on the service`()

            val response = `when getHeroes gets called on the network`()

            `then the response should fail with the service exception`(response)
            coVerify(exactly = 1) { marvelService.getHeroes(offset = offset, limit = limit) }
        }

    @Test
    fun `Successful response performing hero details fetch returns Success`() =
        runTest {
            `given a response is returned when searchHero gets called on the service`()

            val response = `when getHeroDetails gets called on the network`()

            `then the hero details response should be of type Success`(response)
            `then the hero details should contain the hero`(response)
        }

    @Test
    fun `Empty results performing hero details fetch returns Error`() =
        runTest {
            `given an empty response is returned when searchHero gets called on the service`()

            val response = `when getHeroDetails gets called on the network`()

            `then the hero details response should be of type Error`(response)
        }

    @Test
    fun `Missing data performing hero details fetch returns Error`() =
        runTest {
            `given a response with no data is returned when searchHero gets called on the service`()

            val response = `when getHeroDetails gets called on the network`()

            `then the hero details response should be of type Error`(response)
        }

    @Test
    fun `Error performing hero details fetch returns Error`() =
        runTest {
            `given an exception is thrown when searchHero gets called on the service`()

            val response = `when getHeroDetails gets called on the network`()

            `then the response should fail with the service exception`(response)
        }

    @Test
    fun `Error performing getComicThumbnail returns Error`() =
        runTest {
            `given an exception is thrown when searchComic gets called on the service`()

            val response = `when getComicThumbnail gets called on the network`()

            `then the response should fail with the service exception`(response)
        }

    private fun `given a response is returned when getHeroes gets called on the service`() {
        coEvery { marvelService.getHeroes(offset = offset, limit = limit) } returns
            HeroResults(
                data = SearchData(
                    offset = 0,
                    limit = limit,
                    total = 1,
                    count = 1,
                    results = listOf(
                        HeroDto(
                            id = 0,
                            name = "Batman",
                            thumbnail = ImageDto(
                                "path",
                                "extension",
                            ),
                        ),
                    ),
                ),
            )
    }

    private fun `given a response with no data is returned when getHeroes gets called on the service`() {
        coEvery { marvelService.getHeroes(offset = offset, limit = limit) } returns
            HeroResults()
    }

    private fun `given a response is returned when searchHero gets called on the service`() {
        coEvery { marvelService.searchHero(heroId) } returns
            HeroResults(
                data = SearchData(
                    results = listOf(
                        HeroDto(
                            id = heroId,
                            name = "Batman",
                            thumbnail = ImageDto(
                                "path",
                                "extension",
                            ),
                        ),
                    ),
                ),
            )
    }

    private fun `given an empty response is returned when searchHero gets called on the service`() {
        coEvery { marvelService.searchHero(heroId) } returns
            HeroResults(
                data = SearchData(results = emptyList()),
            )
    }

    private fun `given a response with no data is returned when searchHero gets called on the service`() {
        coEvery { marvelService.searchHero(heroId) } returns
            HeroResults()
    }

    private fun `given an exception is thrown when searchHero gets called on the service`() {
        coEvery { marvelService.searchHero(heroId) } throws serviceException
    }

    private fun `given a response is returned when searchComic gets called on the service`() {
        coEvery { marvelService.searchComic(comicId) } returns
            ComicResults(
                data = ComicDataContainer(
                    results = listOf(
                        ComicDto(
                            id = 123,
                            title = "title",
                            thumbnail = ImageDto(
                                "path",
                                "extension",
                            ),
                        ),
                    ),
                ),
            )
    }

    @Test
    fun `getHeroes returns hasMorePages false when offset plus result count equals total`() =
        runTest {
            `given a response where offset plus count equals total`()

            val response = `when getHeroes gets called on the network`()

            `then hasMorePages should be false`(response)
        }

    @Test
    fun `getHeroes returns hasMorePages true when more pages remain`() =
        runTest {
            `given a response where offset plus count is less than total`()

            val response = `when getHeroes gets called on the network`()

            `then hasMorePages should be true`(response)
        }

    @Test
    fun `getHeroes returns hasMorePages false when total is null and the page is partial`() =
        runTest {
            `given a response where total is null`()

            val response = `when getHeroes gets called on the network`()

            `then hasMorePages should be false`(response)
        }

    @Test
    fun `getHeroes returns hasMorePages true when total is null and the page is full`() =
        runTest {
            `given a response where total is null and the page is full`()

            val response = `when getHeroes gets called on the network`()

            `then hasMorePages should be true`(response)
        }

    @Test
    fun `getHeroes returns 1-based current page and ceiling total pages`() =
        runTest {
            `given a response with total not divisible by limit`()

            val response = `when getHeroes gets called on the network`()

            assertTrue(response.isSuccess)
            val paginationInfo = response.getOrThrow().paginationInfo
            assertEquals(1, paginationInfo.current)
            assertEquals(2, paginationInfo.total)
            assertEquals(true, paginationInfo.hasMorePages)
        }

    @Test
    fun `getHeroes returns current page 2 for second page offset`() =
        runTest {
            `given a response for the second page`()

            val response = charactersNetwork.getHeroes(20, limit)

            assertTrue(response.isSuccess)
            val paginationInfo = response.getOrThrow().paginationInfo
            assertEquals(2, paginationInfo.current)
            assertEquals(3, paginationInfo.total)
            assertEquals(true, paginationInfo.hasMorePages)
        }

    @Test
    fun `getHeroes falls back to requested offset when api offset is null`() =
        runTest {
            `given a response with null api offset`()

            val response = charactersNetwork.getHeroes(20, limit)

            assertTrue(response.isSuccess)
            assertEquals(2, response.getOrThrow().paginationInfo.current)
        }

    @Test
    fun `getHeroes with zero limit returns Error`() =
        runTest {
            `given a response is returned when getHeroes gets called with zero limit`()

            val response = charactersNetwork.getHeroes(0, 0)

            `then the response should be of type Error`(response)
        }

    private fun `given an exception is thrown when getHeroes gets called on the service`() {
        coEvery { marvelService.getHeroes(offset = offset, limit = limit) } throws serviceException
    }

    private fun `given an exception is thrown when searchComic gets called on the service`() {
        coEvery { marvelService.searchComic(comicId) } throws serviceException
    }

    private fun `given a response where offset plus count equals total`() {
        coEvery { marvelService.getHeroes(offset = offset, limit = limit) } returns
            HeroResults(
                data = SearchData(
                    offset = 0,
                    limit = limit,
                    total = 1,
                    count = 1,
                    results = listOf(
                        HeroDto(id = 0, name = "Hero", thumbnail = ImageDto("path", "jpg")),
                    ),
                ),
            )
    }

    private fun `given a response where offset plus count is less than total`() {
        coEvery { marvelService.getHeroes(offset = offset, limit = limit) } returns
            HeroResults(
                data = SearchData(
                    offset = 0,
                    limit = limit,
                    total = 100,
                    count = limit,
                    results = (1..limit).map {
                        HeroDto(id = it.toLong(), name = "Hero$it", thumbnail = ImageDto("path", "jpg"))
                    },
                ),
            )
    }

    private fun `given a response where total is null`() {
        coEvery { marvelService.getHeroes(offset = offset, limit = limit) } returns
            HeroResults(
                data = SearchData(
                    offset = 0,
                    limit = limit,
                    total = null,
                    count = 1,
                    results = listOf(
                        HeroDto(id = 0, name = "Hero", thumbnail = ImageDto("path", "jpg")),
                    ),
                ),
            )
    }

    private fun `given a response where total is null and the page is full`() {
        coEvery { marvelService.getHeroes(offset = offset, limit = limit) } returns
            HeroResults(
                data = SearchData(
                    offset = 0,
                    limit = limit,
                    total = null,
                    count = limit,
                    results = (1..limit).map {
                        HeroDto(id = it.toLong(), name = "Hero$it", thumbnail = ImageDto("path", "jpg"))
                    },
                ),
            )
    }

    private fun `given a response with total not divisible by limit`() {
        coEvery { marvelService.getHeroes(offset = offset, limit = limit) } returns
            HeroResults(
                data = SearchData(
                    offset = 0,
                    limit = limit,
                    total = 21,
                    count = limit,
                    results = (1..limit).map {
                        HeroDto(id = it.toLong(), name = "Hero$it", thumbnail = ImageDto("path", "jpg"))
                    },
                ),
            )
    }

    private fun `given a response for the second page`() {
        coEvery { marvelService.getHeroes(offset = 20, limit = limit) } returns
            HeroResults(
                data = SearchData(
                    offset = 20,
                    limit = limit,
                    total = 45,
                    count = limit,
                    results = (21..40).map {
                        HeroDto(id = it.toLong(), name = "Hero$it", thumbnail = ImageDto("path", "jpg"))
                    },
                ),
            )
    }

    private fun `given a response with null api offset`() {
        coEvery { marvelService.getHeroes(offset = 20, limit = limit) } returns
            HeroResults(
                data = SearchData(
                    offset = null,
                    limit = limit,
                    total = 45,
                    count = limit,
                    results = (21..40).map {
                        HeroDto(id = it.toLong(), name = "Hero$it", thumbnail = ImageDto("path", "jpg"))
                    },
                ),
            )
    }

    private fun `given a response is returned when getHeroes gets called with zero limit`() {
        coEvery { marvelService.getHeroes(offset = 0, limit = 0) } returns
            HeroResults(
                data = SearchData(
                    offset = 0,
                    limit = 0,
                    total = 1,
                    count = 1,
                    results = listOf(
                        HeroDto(id = 0, name = "Hero", thumbnail = ImageDto("path", "jpg")),
                    ),
                ),
            )
    }

    private suspend fun `when getHeroes gets called on the network`(): Result<HeroesResult> {
        return charactersNetwork.getHeroes(offset, limit)
    }

    private suspend fun `when getHeroDetails gets called on the network`(): Result<HeroDto> {
        return charactersNetwork.getHeroDetails(heroId)
    }

    private suspend fun `when getComicThumbnail gets called on the network`(): Result<String> {
        return charactersNetwork.getComicThumbnail(comicId)
    }

    private fun `then the hero details response should be of type Success`(response: Result<HeroDto>) {
        assertTrue(response.isSuccess)
    }

    private fun `then the hero details should contain the hero`(response: Result<HeroDto>) {
        assertEquals(heroId, response.getOrThrow().id)
    }

    private fun `then the hero details response should be of type Error`(response: Result<HeroDto>) {
        assertTrue(response.isFailure)
    }

    private fun `then the response should be of type Success`(response: Result<HeroesResult>) {
        assertTrue(response.isSuccess)
    }

    private fun `then the searchComic response should be of type Success`(response: Result<String>) {
        assertTrue(response.isSuccess)
    }

    private fun `then there should be one element in the returned data`(response: Result<HeroesResult>) {
        assertEquals(Result.success(1), response.map { it.characters!!.size })
    }

    private fun `then there should be one element in the returned data from searchComic`(response: Result<String>) {
        assertEquals(Result.success("path.extension"), response.map { it })
    }

    private fun `then the response should be of type Error`(response: Result<HeroesResult>) {
        assertTrue(response.isFailure)
    }

    private fun `then the response should fail with the service exception`(response: Result<*>) {
        assertSame(serviceException, response.exceptionOrNull())
    }

    private fun `then hasMorePages should be false`(response: Result<HeroesResult>) {
        assertTrue(response.isSuccess)
        assertEquals(false, response.getOrThrow().paginationInfo.hasMorePages)
    }

    private fun `then hasMorePages should be true`(response: Result<HeroesResult>) {
        assertTrue(response.isSuccess)
        assertEquals(true, response.getOrThrow().paginationInfo.hasMorePages)
    }
}
