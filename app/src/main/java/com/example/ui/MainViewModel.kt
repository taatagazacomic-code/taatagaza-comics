package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppPreferences
import com.example.data.local.TaatagazaDatabase
import com.example.data.local.UserPrefsSnapshot
import com.example.data.model.BackendSyncState
import com.example.data.model.ComicSeries
import com.example.data.model.ReaderMode
import com.example.data.model.ReadingProgressItem
import com.example.data.repository.ComicRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MainUiState(
    val comics: List<ComicSeries> = emptyList(),
    val bookmarkIds: Set<String> = emptySet(),
    val readingProgress: List<ReadingProgressItem> = emptyList(),
    val syncState: BackendSyncState = BackendSyncState.Offline,
    val prefs: UserPrefsSnapshot = UserPrefsSnapshot(
        apiBaseUrl = AppPreferences.DEFAULT_API_BASE_URL,
        darkTheme = true,
        readerMode = ReaderMode.VERTICAL,
        lastSyncedAtMillis = 0L,
    ),
    val selectedGenre: String = "All",
    val searchQuery: String = "",
    val selectedStatusFilter: String = "All",
    val selectedSort: String = "Popular",
    val isLoading: Boolean = true,
) {
    val featuredDrops: List<ComicSeries>
        get() = comics.filter { it.isLiveFeatured }.ifEmpty { comics.take(3) }

    val availableGenres: List<String>
        get() = listOf("All") + comics.map { it.genre }.distinct().sorted()

    val filteredLiveComics: List<ComicSeries>
        get() = if (selectedGenre == "All") comics else comics.filter { it.genre == selectedGenre }

    val exploreResults: List<ComicSeries>
        get() {
            val q = searchQuery.trim().lowercase()
            return comics
                .filter { comic ->
                    val matchesQuery = q.isEmpty() ||
                        comic.title.lowercase().contains(q) ||
                        comic.creator.lowercase().contains(q) ||
                        comic.genre.lowercase().contains(q) ||
                        comic.synopsis.lowercase().contains(q)
                    val matchesStatus = when (selectedStatusFilter) {
                        "Live Drop" -> comic.status.displayName == "Live Drop"
                        "Ongoing" -> comic.status.displayName == "Ongoing"
                        "Completed" -> comic.status.displayName == "Completed"
                        else -> true
                    }
                    matchesQuery && matchesStatus
                }
                .let { list ->
                    when (selectedSort) {
                        "A–Z" -> list.sortedBy { it.title }
                        "Latest" -> list.sortedByDescending { it.totalChapters }
                        else -> list.sortedByDescending { it.rating }
                    }
                }
        }

    val bookmarkedComics: List<ComicSeries>
        get() = comics.filter { bookmarkIds.contains(it.id) }

    val latestProgressPair: Pair<ComicSeries, ReadingProgressItem>?
        get() {
            val latest = readingProgress.firstOrNull() ?: return null
            val series = comics.find { it.id == latest.seriesId } ?: return null
            return series to latest
        }

    fun progressFor(seriesId: String): ReadingProgressItem? =
        readingProgress.find { it.seriesId == seriesId }

    fun findSeries(seriesId: String): ComicSeries? =
        comics.find { it.id == seriesId }
}

private data class FilterState(
    val genre: String = "All",
    val query: String = "",
    val status: String = "All",
    val sort: String = "Popular",
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = TaatagazaDatabase.getInstance(application)
    private val preferences = AppPreferences(application)
    private val repository = ComicRepository(db.dao(), preferences)

    private val filters = MutableStateFlow(FilterState())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    val uiState: StateFlow<MainUiState> = combine(
        repository.comics,
        repository.bookmarkIds,
        repository.readingProgress,
        repository.syncState,
        repository.preferencesFlow,
        filters,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val comics = values[0] as List<ComicSeries>
        @Suppress("UNCHECKED_CAST")
        val bookmarks = values[1] as Set<String>
        @Suppress("UNCHECKED_CAST")
        val progress = values[2] as List<ReadingProgressItem>
        val syncState = values[3] as BackendSyncState
        val prefs = values[4] as UserPrefsSnapshot
        val filterState = values[5] as FilterState

        MainUiState(
            comics = comics,
            bookmarkIds = bookmarks,
            readingProgress = progress,
            syncState = syncState,
            prefs = prefs,
            selectedGenre = filterState.genre,
            searchQuery = filterState.query,
            selectedStatusFilter = filterState.status,
            selectedSort = filterState.sort,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState(),
    )

    fun selectGenre(genre: String) {
        filters.value = filters.value.copy(genre = genre)
    }

    fun updateSearchQuery(query: String) {
        filters.value = filters.value.copy(query = query)
    }

    fun selectStatusFilter(status: String) {
        filters.value = filters.value.copy(status = status)
    }

    fun selectSort(sort: String) {
        filters.value = filters.value.copy(sort = sort)
    }

    fun toggleBookmark(seriesId: String) {
        val currentlySaved = uiState.value.bookmarkIds.contains(seriesId)
        viewModelScope.launch {
            repository.toggleBookmark(seriesId, currentlySaved)
        }
    }

    fun saveReadingProgress(seriesId: String, chapterNumber: Int, currentPage: Int, totalPages: Int) {
        viewModelScope.launch {
            repository.saveProgress(seriesId, chapterNumber, currentPage, totalPages)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearReadingHistory()
        }
    }

    fun toggleDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            repository.setDarkTheme(enabled)
        }
    }

    fun setReaderMode(mode: ReaderMode) {
        viewModelScope.launch {
            repository.setReaderMode(mode)
        }
    }

    fun updateApiBaseUrl(url: String) {
        viewModelScope.launch {
            repository.updateApiBaseUrl(url)
        }
    }

    fun testAndSyncBackend(url: String) {
        viewModelScope.launch {
            repository.testConnectionAndSync(url)
        }
    }
}
