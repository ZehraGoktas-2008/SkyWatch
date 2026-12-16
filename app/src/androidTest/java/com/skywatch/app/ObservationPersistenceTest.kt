package com.skywatch.app

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.skywatch.app.data.ObservationEntity
import com.skywatch.app.data.SkyWatchDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ObservationPersistenceTest {
    private lateinit var database: SkyWatchDatabase

    @Before fun createDatabase() {
        database = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), SkyWatchDatabase::class.java).allowMainThreadQueries().build()
    }

    @After fun closeDatabase() { database.close() }

    @Test fun observationCanBeCreatedUpdatedAndDeleted() = runBlocking {
        val dao = database.observations()
        val id = dao.insert(ObservationEntity(observedAt = 1_800_000_000_000, location = "Ankara", latitude = 39.9, longitude = 32.8, title = "Ay gözlemi", notes = "İlk not", photoUris = "content://photo/1"))
        assertEquals("İlk not", dao.find(id)?.notes)
        dao.update(dao.find(id)!!.copy(notes = "Düzenlenen not"))
        assertEquals("Düzenlenen not", dao.observeAll().first().single().notes)
        dao.delete(id)
        assertEquals(0, dao.observeAll().first().size)
    }
}
