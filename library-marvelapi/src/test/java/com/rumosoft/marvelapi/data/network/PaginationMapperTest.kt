package com.rumosoft.marvelapi.data.network

import com.rumosoft.marvelapi.data.network.apimodels.PaginationInfo
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class PaginationMapperTest {
    @Test
    fun `When total is zero there are no pages and no more pages to load`() {
        val paginationInfo = buildPaginationInfo(
            requestOffset = 0,
            apiOffset = 0,
            apiTotal = 0,
            fetchedCount = 0,
            limit = 20,
        )

        assertEquals(PaginationInfo(current = 1, total = 0, hasMorePages = false), paginationInfo)
    }
}
