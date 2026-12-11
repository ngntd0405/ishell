package com.ngntd.dynamicisland

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LatestArtworkRequestTest {
    @Test
    fun `only latest artwork request can publish`() {
        val requests = LatestArtworkRequest()
        val first = requests.begin()
        val second = requests.begin()

        assertFalse(requests.isCurrent(first))
        assertTrue(requests.isCurrent(second))
    }

    @Test
    fun `invalidate prevents in-flight artwork from publishing`() {
        val requests = LatestArtworkRequest()
        val request = requests.begin()

        requests.invalidate()

        assertFalse(requests.isCurrent(request))
    }
}
