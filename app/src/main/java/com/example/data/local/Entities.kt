package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_comics")
data class ComicEntity(
    @PrimaryKey val id: String,
    val title: String,
    val creator: String,
    val genre: String,
    val status: String,
    val rating: Float,
    val synopsis: String,
    val totalChapters: Int,
    val liveScheduleNote: String,
    val coverKey: String,
    val remoteCoverUrl: String?,
    val isLiveFeatured: Boolean,
    val accentHex: Long,
    val isFromRemote: Boolean,
    val updatedAtMillis: Long,
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val seriesId: String,
    val savedAtMillis: Long,
)

@Entity(tableName = "reading_progress")
data class ReadingProgressEntity(
    @PrimaryKey val seriesId: String,
    val chapterNumber: Int,
    val currentPage: Int,
    val totalPages: Int,
    val updatedAtMillis: Long,
)
