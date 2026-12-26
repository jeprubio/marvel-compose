package com.rumosoft.marvelapi.data.network.apimodels

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

internal class ThumbnailUrlTest {
    @Test
    fun `Path and extension are joined`() {
        assertEquals("https://host/image.jpg", ImageDto("https://host/image", "jpg").toThumbnailUrl())
    }

    @Test
    fun `Http urls are converted to https`() {
        assertEquals("https://host/image.jpg", ImageDto("http://host/image", "jpg").toThumbnailUrl())
    }

    @Test
    fun `Missing or blank path returns null`() {
        assertNull(ImageDto(path = null, extension = "jpg").toThumbnailUrl())
        assertNull(ImageDto(path = " ", extension = "jpg").toThumbnailUrl())
    }

    @Test
    fun `Missing or blank extension returns null`() {
        assertNull(ImageDto(path = "https://host/image", extension = null).toThumbnailUrl())
        assertNull(ImageDto(path = "https://host/image", extension = "").toThumbnailUrl())
    }

    @Test
    fun `Marvel placeholder image returns null`() {
        assertNull(ImageDto("https://host/image_not_available", "jpg").toThumbnailUrl())
    }

    @Test
    fun `Comic thumbnail follows the same rules`() {
        val comic = ComicDto(id = 1)

        assertNull(comic.getThumbnail())
        assertNull(comic.copy(thumbnail = ImageDto("https://host/image", null)).getThumbnail())
        assertEquals(
            "https://host/image.jpg",
            comic.copy(thumbnail = ImageDto("http://host/image", "jpg")).getThumbnail(),
        )
    }
}
