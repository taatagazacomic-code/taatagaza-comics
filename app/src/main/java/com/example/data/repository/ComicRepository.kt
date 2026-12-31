package com.example.data.repository

import com.example.data.local.AppPreferences
import com.example.data.local.BookmarkEntity
import com.example.data.local.ComicEntity
import com.example.data.local.ReadingProgressEntity
import com.example.data.local.SeedCatalog
import com.example.data.local.TaatagazaDao
import com.example.data.local.UserPrefsSnapshot
import com.example.data.model.BackendSyncState
import com.example.data.model.ComicSeries
import com.example.data.model.ReaderMode
import com.example.data.model.ReadingProgressItem
import com.example.data.model.SeriesStatus
import com.example.data.remote.TaatagazaApiFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class ComicRepository(
    private val dao: TaatagazaDao,
    private val preferences: AppPreferences,
) {
    private val _syncState = MutableStateFlow<BackendSyncState>(BackendSyncState.Offline)
    val syncState: StateFlow<BackendSyncState> = _syncState.asStateFlow()

    val comics: Flow<List<ComicSeries>> = dao.observeComics().map { entities ->
        entities.map(SeedCatalog::toDomain)
    }

    val bookmarkIds: Flow<Set<String>> = dao.observeBookmarkIds().map { it.toSet() }

    val readingProgress: Flow<List<ReadingProgressItem>> = dao.observeReadingProgress().map { rows ->
        rows.map {
            ReadingProgressItem(
                seriesId = it.seriesId,
                chapterNumber = it.chapterNumber,
                currentPage = it.currentPage,
                totalPages = it.totalPages,
                updatedAtMillis = it.updatedAtMillis,
            )
        }
    }

    val preferencesFlow: Flow<UserPrefsSnapshot> = preferences.preferencesFlow

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (dao.countComics() == 0) {
            dao.upsertComics(SeedCatalog.initialEntities())
        }
    }

    suspend fun toggleBookmark(seriesId: String, currentlyBookmarked: Boolean) = withContext(Dispatchers.IO) {
        if (currentlyBookmarked) {
            dao.removeBookmark(seriesId)
        } else {
            dao.addBookmark(BookmarkEntity(seriesId = seriesId, savedAtMillis = System.currentTimeMillis()))
        }
    }

    suspend fun saveProgress(seriesId: String, chapterNumber: Int, currentPage: Int, totalPages: Int) =
        withContext(Dispatchers.IO) {
            dao.upsertReadingProgress(
                ReadingProgressEntity(
                    seriesId = seriesId,
                    chapterNumber = chapterNumber,
                    currentPage = currentPage.coerceAtLeast(1),
                    totalPages = totalPages.coerceAtLeast(1),
                    updatedAtMillis = System.currentTimeMillis(),
                )
            )
        }

    suspend fun clearReadingHistory() = withContext(Dispatchers.IO) {
        dao.clearReadingProgress()
    }

    suspend fun updateApiBaseUrl(url: String) {
        preferences.setApiBaseUrl(url)
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        preferences.setDarkTheme(enabled)
    }

    suspend fun setReaderMode(mode: ReaderMode) {
        preferences.setReaderMode(mode)
    }

    suspend fun testConnectionAndSync(rawUrl: String) = withContext(Dispatchers.IO) {
        val normalized = TaatagazaApiFactory.normalizeAndValidateUrl(rawUrl)
        if (normalized == null) {
            _syncState.value = BackendSyncState.Error(
                serverUrl = rawUrl,
                reason = "Invalid URL. Use http:// or https://",
            )
            return@withContext
        }

        preferences.setApiBaseUrl(normalized)
        _syncState.value = BackendSyncState.Checking

        try {
            val api = TaatagazaApiFactory.create(normalized)
            val health = api.health()
            val remoteComics = runCatching { api.getComics() }.getOrDefault(emptyList())
            val now = System.currentTimeMillis()

            if (remoteComics.isNotEmpty()) {
                val mapped = remoteComics.mapIndexed { idx, dto ->
                    val fallbackCover = when (idx % 3) {
                        0 -> SeedCatalog.COVER_CYBER
                        1 -> SeedCatalog.COVER_MYTH
                        else -> SeedCatalog.COVER_NOIR
                    }
                    val statusEnum = when (dto.status?.uppercase()) {
                        "LIVE_DROP", "LIVE" -> SeriesStatus.LIVE_DROP
                        "COMPLETED" -> SeriesStatus.COMPLETED
                        else -> SeriesStatus.ONGOING
                    }
                    ComicEntity(
                        id = dto.id,
                        title = dto.title,
                        creator = dto.creator ?: "Taatagaza Studio",
                        genre = dto.genre ?: "Action",
                        status = statusEnum.name,
                        rating = (dto.rating ?: 4.5f).coerceIn(1f, 5f),
                        synopsis = dto.synopsis ?: "Synced from your live Taatagaza Comics backend.",
                        totalChapters = (dto.totalChapters ?: 4).coerceAtLeast(1),
                        liveScheduleNote = dto.liveScheduleNote ?: "Live API Sync",
                        coverKey = fallbackCover,
                        remoteCoverUrl = dto.coverUrl,
                        isLiveFeatured = dto.isLiveFeatured ?: (idx < 3),
                        accentHex = when (idx % 3) {
                            0 -> 0xFFFF5A36
                            1 -> 0xFF2CEAA3
                            else -> 0xFFFFC857
                        },
                        isFromRemote = true,
                        updatedAtMillis = now,
                    )
                }
                dao.clearRemoteComics()
                dao.upsertComics(mapped)
            }

            preferences.setLastSyncedAt(now)
            _syncState.value = BackendSyncState.Connected(
                serverUrl = normalized,
                syncedSeriesCount = remoteComics.size,
                healthVersion = health.version ?: "1.0",
                syncedAtMillis = now,
            )
        } catch (e: Exception) {
            val detail = e.localizedMessage?.take(120) ?: "Connection refused"
            _syncState.value = BackendSyncState.Error(
                serverUrl = normalized,
                reason = detail,
            )
        }
    }
}
