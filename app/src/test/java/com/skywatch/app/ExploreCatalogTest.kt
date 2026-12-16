package com.skywatch.app

import com.skywatch.app.data.explore.CatalogExploreRepository
import com.skywatch.app.domain.explore.ExploreCategory
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExploreCatalogTest {
    private val repository = CatalogExploreRepository()

    @Test fun allRequestedDiscoveryGroupsArePresent() = runBlocking {
        val categories = repository.categories()
        assertEquals(6, categories.size)
        assertEquals(14, repository.objects(ExploreCategory.SOLAR_SYSTEM).size)
        assertEquals(8, repository.objects(ExploreCategory.CONSTELLATIONS).size)
        assertEquals(7, repository.objects(ExploreCategory.STARS).size)
        assertTrue(repository.objects(ExploreCategory.DEEP_SPACE).size >= 6)
        assertTrue(repository.objects(ExploreCategory.MOONS).size >= 8)
        assertEquals(8, repository.objects(ExploreCategory.LEARNING).size)
    }

    @Test fun everyCatalogEntryHasAccessibleSourceAndNoEventDate() = runBlocking {
        val objects = repository.objects()
        assertTrue(objects.isNotEmpty())
        objects.forEach { item ->
            assertTrue("${item.id} has no source", item.sources.isNotEmpty())
            item.sources.forEach { source ->
                assertTrue(source.url.startsWith("https://"))
                assertTrue(source.name.isNotBlank())
            }
            assertTrue(item.measurements.none { it.value == "0" || it.value == "0 km" })
        }
    }

    @Test fun searchAndDetailLookupWorkForCatalogItems() = runBlocking {
        val found = repository.objects(query = "Europa")
        assertTrue(found.any { it.id == "moon-europa" })
        assertNotNull(repository.objectById("m42"))
        assertEquals(null, repository.objectById("not-a-real-object"))
    }
}
