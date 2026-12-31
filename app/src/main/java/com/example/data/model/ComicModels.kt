package com.example.data.model

import androidx.annotation.DrawableRes

enum class ReaderMode(val label: String) {
    VERTICAL("Scroll"),
    PAGED("Paged"),
}

enum class SeriesStatus(val displayName: String) {
    LIVE_DROP("Live Drop"),
    ONGOING("Ongoing"),
    COMPLETED("Completed"),
}

data class ComicSeries(
    val id: String,
    val title: String,
    val creator: String,
    val genre: String,
    val status: SeriesStatus,
    val rating: Float,
    val synopsis: String,
    val totalChapters: Int,
    val liveScheduleNote: String,
    @DrawableRes val coverRes: Int,
    val remoteCoverUrl: String? = null,
    val isLiveFeatured: Boolean = false,
    val accentHex: Long = 0xFFFF5A36,
    val source: DataSourceType = DataSourceType.LOCAL_SEED,
    val chapters: List<ComicChapter> = emptyList(),
)

enum class DataSourceType {
    LOCAL_SEED,
    REMOTE_API,
}

data class ComicChapter(
    val id: String,
    val seriesId: String,
    val number: Int,
    val title: String,
    val releaseDate: String,
    val pageCount: Int,
    val isLiveDrop: Boolean = false,
    val pages: List<ComicPage> = emptyList(),
)

data class ComicPage(
    val pageNumber: Int,
    val chapterTitle: String,
    val sceneTag: String,
    val narration: String,
    val speaker: String? = null,
    val dialogue: String? = null,
    val soundEffect: String? = null,
    val moodIndex: Int = 0,
    val remoteImageUrl: String? = null,
)

data class ReadingProgressItem(
    val seriesId: String,
    val chapterNumber: Int,
    val currentPage: Int,
    val totalPages: Int,
    val updatedAtMillis: Long,
) {
    val progressFraction: Float
        get() = if (totalPages <= 0) 0f else (currentPage.toFloat() / totalPages.toFloat()).coerceIn(0f, 1f)
}

sealed interface BackendSyncState {
    data object Offline : BackendSyncState
    data object Checking : BackendSyncState
    data class Connected(
        val serverUrl: String,
        val syncedSeriesCount: Int,
        val healthVersion: String,
        val syncedAtMillis: Long,
    ) : BackendSyncState

    data class Error(
        val serverUrl: String,
        val reason: String,
    ) : BackendSyncState
}
