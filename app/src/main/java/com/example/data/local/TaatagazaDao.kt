package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TaatagazaDao {
    @Query("SELECT * FROM cached_comics ORDER BY isLiveFeatured DESC, rating DESC")
    fun observeComics(): Flow<List<ComicEntity>>

    @Query("SELECT COUNT(*) FROM cached_comics")
    suspend fun countComics(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertComics(comics: List<ComicEntity>)

    @Query("DELETE FROM cached_comics WHERE isFromRemote = 1")
    suspend fun clearRemoteComics()

    @Query("SELECT seriesId FROM bookmarks ORDER BY savedAtMillis DESC")
    fun observeBookmarkIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addBookmark(entity: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE seriesId = :seriesId")
    suspend fun removeBookmark(seriesId: String)

    @Query("SELECT * FROM reading_progress ORDER BY updatedAtMillis DESC")
    fun observeReadingProgress(): Flow<List<ReadingProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReadingProgress(entity: ReadingProgressEntity)

    @Query("DELETE FROM reading_progress")
    suspend fun clearReadingProgress()
}
