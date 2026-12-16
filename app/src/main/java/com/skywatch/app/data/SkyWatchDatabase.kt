package com.skywatch.app.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AstronomyEventDao {
    @Query("SELECT * FROM astronomy_events ORDER BY startsAt") fun observeAll(): Flow<List<AstronomyEventEntity>>
    @Query("SELECT * FROM astronomy_events WHERE id = :id") suspend fun find(id: String): AstronomyEventEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertAll(events: List<AstronomyEventEntity>)
    @Query("DELETE FROM astronomy_events WHERE lastUpdated < :timestamp") suspend fun deleteOlderThan(timestamp: Long)
}

@Dao
interface ObservationDao {
    @Query("SELECT * FROM observation_entries ORDER BY observedAt DESC") fun observeAll(): Flow<List<ObservationEntity>>
    @Query("SELECT * FROM observation_entries WHERE id = :id") suspend fun find(id: Long): ObservationEntity?
    @Insert suspend fun insert(entry: ObservationEntity): Long
    @Update suspend fun update(entry: ObservationEntity)
    @Query("DELETE FROM observation_entries WHERE id = :id") suspend fun delete(id: Long)
}

@Database(entities = [AstronomyEventEntity::class, ObservationEntity::class], version = 1, exportSchema = true)
abstract class SkyWatchDatabase : RoomDatabase() {
    abstract fun astronomyEvents(): AstronomyEventDao
    abstract fun observations(): ObservationDao
    companion object {
        @Volatile private var instance: SkyWatchDatabase? = null
        fun get(context: Context): SkyWatchDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, SkyWatchDatabase::class.java, "skywatch.db").build().also { instance = it }
        }
    }
}
