package com.skywatch.app.data.explore

import com.skywatch.app.domain.explore.ExploreCategory
import com.skywatch.app.domain.explore.ExploreObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface ExploreRepository {
    suspend fun categories(): List<ExploreCategory>
    suspend fun objects(category: ExploreCategory? = null, query: String = ""): List<ExploreObject>
    suspend fun objectById(id: String): ExploreObject?
}

/** Local, source-linked catalogue. The repository can later be replaced by a remote/cache implementation. */
class CatalogExploreRepository : ExploreRepository {
    override suspend fun categories() = withContext(Dispatchers.IO) { ExploreCatalog.categories() }
    override suspend fun objects(category: ExploreCategory?, query: String) = withContext(Dispatchers.IO) {
        val needle = query.trim()
        ExploreCatalog.all.filter { (category == null || it.category == category) &&
            (needle.isBlank() || listOf(it.title, it.kind, it.summary, it.description).any { value -> value.contains(needle, true) }) }
    }
    override suspend fun objectById(id: String) = withContext(Dispatchers.IO) { ExploreCatalog.get(id) }
}
