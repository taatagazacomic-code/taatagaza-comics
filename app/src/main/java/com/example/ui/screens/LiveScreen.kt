package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BackendSyncState
import com.example.data.model.ComicSeries
import com.example.ui.MainUiState
import com.example.ui.components.ComicCoverImage
import com.example.ui.components.ContinueReadingCard
import com.example.ui.components.EditorialComicCard
import com.example.ui.components.LivePulseBadge
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.LiveEmerald

@Composable
fun LiveScreen(
    uiState: MainUiState,
    isExpanded: Boolean,
    onSelectGenre: (String) -> Unit,
    onOpenSeries: (String) -> Unit,
    onContinueReading: (String, Int) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenBackendHub: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val premiereSeries = uiState.featuredDrops.firstOrNull()
    val filteredComics = uiState.filteredLiveComics
    val columns = if (isExpanded) 3 else 2
    val rows = filteredComics.chunked(columns)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("live_feed_list"),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // Editorial Hero Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isExpanded) 300.dp else 280.dp),
            ) {
                ComicCoverImage(
                    coverRes = R.drawable.img_hero_showcase,
                    remoteUrl = null,
                    contentDescription = stringResource(R.string.brand_full_title),
                    modifier = Modifier.fillMaxSize(),
                )

                // Dramatic ink gradient scrim
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0f to Color(0x99111014),
                                    0.45f to Color(0x44111014),
                                    1f to MaterialTheme.colorScheme.background,
                                )
                            )
                        ),
                )

                // Top brand bar inside hero
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = "TAATAGAZA",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color(0xFFF6F1E9),
                        )
                    }

                    val isConnected = uiState.syncState is BackendSyncState.Connected
                    Surface(
                        color = Color(0xCC111014),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(
                            1.dp,
                            if (isConnected) LiveEmerald.copy(alpha = 0.6f) else AmberSecondary.copy(alpha = 0.5f),
                        ),
                        modifier = Modifier
                            .testTag("sync_status_pill")
                            .clickable(onClick = onOpenBackendHub),
                    ) {
                        Text(
                            text = stringResource(
                                if (isConnected) R.string.badge_live_sync else R.string.badge_sample_catalog
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isConnected) LiveEmerald else AmberSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        )
                    }
                }

                // Bottom hero text & CTA
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    LivePulseBadge(
                        label = stringResource(R.string.hero_kicker),
                        dotColor = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = stringResource(R.string.hero_headline),
                        style = MaterialTheme.typography.displayMedium,
                        color = Color(0xFFF6F1E9),
                    )
                    if (premiereSeries != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(top = 4.dp),
                        ) {
                            Button(
                                onClick = { onOpenSeries(premiereSeries.id) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                                modifier = Modifier.testTag("hero_open_premiere_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoStories,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.hero_cta))
                            }
                            Text(
                                text = premiereSeries.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFFE5DDD0),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        // Continue Reading Banner (if user has progress)
        uiState.latestProgressPair?.let { (series, progress) ->
            item {
                ContinueReadingCard(
                    series = series,
                    progress = progress,
                    onContinue = { onContinueReading(series.id, progress.chapterNumber) },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }

        // Featured Live Drops horizontal carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = stringResource(R.string.section_featured_drops),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(uiState.featuredDrops, key = { "drop_${it.id}" }) { series ->
                        FeaturedDropCard(
                            series = series,
                            onClick = { onOpenSeries(series.id) },
                        )
                    }
                }
            }
        }

        // Genre Filter Chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.section_series_shelf),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(uiState.availableGenres, key = { it }) { genre ->
                        val selected = uiState.selectedGenre == genre
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectGenre(genre) },
                            label = {
                                Text(
                                    text = genre,
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier.testTag("genre_chip_${genre.lowercase()}"),
                        )
                    }
                }
            }
        }

        // Series Shelf Grid Rows
        items(rows) { rowItems ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                rowItems.forEach { series ->
                    EditorialComicCard(
                        series = series,
                        isBookmarked = uiState.bookmarkIds.contains(series.id),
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

@Composable
private fun FeaturedDropCard(
    series: ComicSeries,
    onClick: () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .width(268.dp)
            .height(140.dp)
            .testTag("featured_drop_${series.id}")
            .clickable(onClick = onClick),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            ComicCoverImage(
                coverRes = series.coverRes,
                remoteUrl = series.remoteCoverUrl,
                contentDescription = series.title,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xEE111014), Color(0x88111014), Color(0x22111014))
                        )
                    ),
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = LiveEmerald,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = series.liveScheduleNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = LiveEmerald,
                        maxLines = 1,
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = series.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFFF6F1E9),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = series.creator,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFBEB7AC),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
