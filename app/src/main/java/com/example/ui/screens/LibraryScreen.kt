package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ComicSeries
import com.example.data.model.ReadingProgressItem
import com.example.ui.MainUiState
import com.example.ui.components.ComicCoverImage
import com.example.ui.components.EditorialComicCard
import com.example.ui.components.EmptyStateView

@Composable
fun LibraryScreen(
    uiState: MainUiState,
    isExpanded: Boolean,
    onOpenSeries: (String) -> Unit,
    onContinueReading: (String, Int) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onClearHistory: () -> Unit,
    onBrowseCatalog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val savedComics = uiState.bookmarkedComics
    val historyPairs = uiState.readingProgress.mapNotNull { item ->
        uiState.findSeries(item.seriesId)?.let { it to item }
    }
    val columns = if (isExpanded) 3 else 2

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.library_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                if (selectedTab == 1 && historyPairs.isNotEmpty()) {
                    TextButton(
                        onClick = onClearHistory,
                        modifier = Modifier.testTag("clear_history_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.action_clear_history))
                    }
                }
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("library_tab_saved"),
                ) {
                    Text("${stringResource(R.string.library_tab_saved)} (${savedComics.size})")
                }
                SegmentedButton(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("library_tab_history"),
                ) {
                    Text("${stringResource(R.string.library_tab_history)} (${historyPairs.size})")
                }
            }
        }

        if (selectedTab == 0) {
            if (savedComics.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Rounded.BookmarkBorder,
                    title = stringResource(R.string.library_saved_empty_title),
                    subtitle = stringResource(R.string.library_saved_empty_subtitle),
                    ctaLabel = stringResource(R.string.action_browse_catalog),
                    onCtaClick = onBrowseCatalog,
                )
            } else {
                val rows = savedComics.chunked(columns)
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(rows) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            rowItems.forEach { series ->
                                EditorialComicCard(
                                    series = series,
                                    isBookmarked = true,
                                    onClick = { onOpenSeries(series.id) },
                                    onToggleBookmark = { onToggleBookmark(series.id) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            repeat(columns - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        } else {
            if (historyPairs.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Rounded.History,
                    title = stringResource(R.string.library_history_empty_title),
                    subtitle = stringResource(R.string.library_history_empty_subtitle),
                    ctaLabel = stringResource(R.string.action_browse_catalog),
                    onCtaClick = onBrowseCatalog,
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(historyPairs, key = { it.first.id }) { (series, progress) ->
                        HistoryRowCard(
                            series = series,
                            progress = progress,
                            onContinue = { onContinueReading(series.id, progress.chapterNumber) },
                            onOpenDetail = { onOpenSeries(series.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryRowCard(
    series: ComicSeries,
    progress: ReadingProgressItem,
    onContinue: () -> Unit,
    onOpenDetail: () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetail),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ComicCoverImage(
                coverRes = series.coverRes,
                remoteUrl = series.remoteCoverUrl,
                contentDescription = series.title,
                modifier = Modifier
                    .width(58.dp)
                    .height(78.dp)
                    .clip(RoundedCornerShape(8.dp)),
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = series.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(
                        R.string.library_progress_format,
                        progress.chapterNumber,
                        progress.currentPage,
                        progress.totalPages,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LinearProgressIndicator(
                    progress = { progress.progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    strokeCap = StrokeCap.Round,
                )
            }

            IconButton(
                onClick = onContinue,
                modifier = Modifier.testTag("history_resume_${series.id}"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(R.string.action_continue_chapter, progress.chapterNumber),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
    }
}
