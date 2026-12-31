package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ComicPage
import com.example.data.model.ComicSeries
import com.example.data.model.ReaderMode
import com.example.ui.components.ComicCoverImage
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.InkBackground
import com.example.ui.theme.InkOnSurface
import com.example.ui.theme.VermilionPrimary
import kotlinx.coroutines.launch

@Composable
fun ReaderScreen(
    series: ComicSeries,
    chapterNumber: Int,
    readerMode: ReaderMode,
    onToggleReaderMode: (ReaderMode) -> Unit,
    onSelectChapter: (Int) -> Unit,
    onPageChanged: (currentPage: Int, totalPages: Int) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val chapter = series.chapters.find { it.number == chapterNumber } ?: series.chapters.firstOrNull()
    val pages = chapter?.pages.orEmpty()
    val totalPages = pages.size.coerceAtLeast(1)

    var chromeVisible by remember { mutableStateOf(true) }
    var currentPage by remember(chapterNumber) { mutableIntStateOf(1) }
    val scope = rememberCoroutineScope()

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { totalPages })
    val listState = rememberLazyListState()

    val visibleVerticalPage by remember {
        derivedStateOf {
            (listState.firstVisibleItemIndex + 1).coerceIn(1, totalPages)
        }
    }

    LaunchedEffect(readerMode, pagerState.currentPage, chapterNumber) {
        if (readerMode == ReaderMode.PAGED) {
            val page = (pagerState.currentPage + 1).coerceIn(1, totalPages)
            currentPage = page
            onPageChanged(page, totalPages)
        }
    }

    LaunchedEffect(readerMode, visibleVerticalPage, chapterNumber) {
        if (readerMode == ReaderMode.VERTICAL) {
            currentPage = visibleVerticalPage
            onPageChanged(visibleVerticalPage, totalPages)
        }
    }

    val hasPrevChapter = series.chapters.any { it.number < chapterNumber }
    val hasNextChapter = series.chapters.any { it.number > chapterNumber }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(InkBackground)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { chromeVisible = !chromeVisible },
            ),
    ) {
        if (readerMode == ReaderMode.VERTICAL) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("reader_vertical_list"),
                contentPadding = PaddingValues(top = 84.dp, bottom = 128.dp, start = 12.dp, end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                itemsIndexed(pages, key = { _, p -> "${chapterNumber}_${p.pageNumber}" }) { _, page ->
                    GraphicNovelPanelCard(
                        series = series,
                        page = page,
                        totalPages = totalPages,
                    )
                }
                item {
                    ReaderEndCard(
                        chapterNumber = chapterNumber,
                        hasNextChapter = hasNextChapter,
                        onNextChapter = { onSelectChapter(chapterNumber + 1) },
                        onClose = onClose,
                    )
                }
            }
        } else {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("reader_horizontal_pager"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 88.dp),
                pageSpacing = 12.dp,
            ) { pageIndex ->
                val page = pages[pageIndex]
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    GraphicNovelPanelCard(
                        series = series,
                        page = page,
                        totalPages = totalPages,
                    )
                }
            }
        }

        // Top chrome overlay
        AnimatedVisibility(
            visible = chromeVisible,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            Surface(
                color = Color(0xEC141318),
                border = BorderStroke(1.dp, Color(0xFF2F2D37)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("reader_close_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_close),
                            tint = InkOnSurface,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = series.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = InkOnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Ch. $chapterNumber · ${chapter?.title.orEmpty()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFBEB7AC),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Surface(
                        color = Color(0xFF25232C),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, VermilionPrimary.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .testTag("reader_mode_toggle")
                            .clickable {
                                val next = if (readerMode == ReaderMode.VERTICAL) {
                                    ReaderMode.PAGED
                                } else {
                                    ReaderMode.VERTICAL
                                }
                                onToggleReaderMode(next)
                            }
                            .padding(horizontal = 2.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Icon(
                                imageVector = if (readerMode == ReaderMode.VERTICAL) {
                                    Icons.Rounded.SwapVert
                                } else {
                                    Icons.Rounded.SwapHoriz
                                },
                                contentDescription = null,
                                tint = VermilionPrimary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = readerMode.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = InkOnSurface,
                            )
                        }
                    }
                }
            }
        }

        // Bottom scrubber chrome
        AnimatedVisibility(
            visible = chromeVisible,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            Surface(
                color = Color(0xEC141318),
                border = BorderStroke(1.dp, Color(0xFF2F2D37)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(
                            onClick = { onSelectChapter(chapterNumber - 1) },
                            enabled = hasPrevChapter,
                            colors = ButtonDefaults.textButtonColors(contentColor = InkOnSurface),
                        ) {
                            Text(stringResource(R.string.reader_prev_chapter))
                        }

                        Text(
                            text = stringResource(R.string.reader_page_counter, currentPage, totalPages),
                            style = MaterialTheme.typography.labelMedium,
                            color = AmberSecondary,
                        )

                        TextButton(
                            onClick = { onSelectChapter(chapterNumber + 1) },
                            enabled = hasNextChapter,
                            colors = ButtonDefaults.textButtonColors(contentColor = VermilionPrimary),
                        ) {
                            Text(stringResource(R.string.reader_next_chapter))
                        }
                    }

                    if (totalPages > 1) {
                        Slider(
                            value = currentPage.toFloat(),
                            onValueChange = { raw ->
                                val targetPage = raw.toInt().coerceIn(1, totalPages)
                                currentPage = targetPage
                                scope.launch {
                                    if (readerMode == ReaderMode.PAGED) {
                                        pagerState.scrollToPage(targetPage - 1)
                                    } else {
                                        listState.scrollToItem(targetPage - 1)
                                    }
                                }
                            },
                            valueRange = 1f..totalPages.toFloat(),
                            steps = (totalPages - 2).coerceAtLeast(0),
                            colors = SliderDefaults.colors(
                                thumbColor = VermilionPrimary,
                                activeTrackColor = VermilionPrimary,
                                inactiveTrackColor = Color(0xFF3A3745),
                            ),
                            modifier = Modifier.testTag("reader_page_slider"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GraphicNovelPanelCard(
    series: ComicSeries,
    page: ComicPage,
    totalPages: Int,
) {
    val accentColor = Color(series.accentHex)
    val alignment = when (page.moodIndex % 4) {
        0 -> Alignment.TopCenter
        1 -> Alignment.Center
        2 -> Alignment.BottomCenter
        else -> Alignment.Center
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF1D1B22),
        border = BorderStroke(2.dp, Color(0xFFF6F1E9).copy(alpha = 0.85f)),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(3f / 4f),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Base artwork tinted dynamically per panel mood
            ComicCoverImage(
                coverRes = series.coverRes,
                remoteUrl = page.remoteImageUrl ?: series.remoteCoverUrl,
                contentDescription = "${series.title} page ${page.pageNumber}",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(if (page.moodIndex % 2 == 0) 0.92f else 0.78f),
            )

            // Mood color wash + comic halftone dots
            Canvas(modifier = Modifier.fillMaxSize()) {
                val washColors = when (page.moodIndex % 3) {
                    0 -> listOf(Color(0x55111014), Color(0xCC111014))
                    1 -> listOf(accentColor.copy(alpha = 0.25f), Color(0xCC0D0E14))
                    else -> listOf(Color(0x33FFC857), Color(0xDD111014))
                }
                drawRect(brush = Brush.verticalGradient(colors = washColors))

                // Subtle halftone grid along top-right & bottom-left
                val step = 22f
                val dotRadius = 2.2f
                var y = step
                while (y < size.height * 0.4f) {
                    var x = size.width * 0.5f
                    while (x < size.width) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.08f),
                            radius = dotRadius,
                            center = Offset(x, y),
                        )
                        x += step
                    }
                    y += step
                }
            }

            // Narration Caption Box (Top)
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp)
                    .fillMaxWidth(0.9f)
                    .background(Color(0xF5F8F2E4), RoundedCornerShape(4.dp))
                    .border(2.dp, Color(0xFF141318), RoundedCornerShape(4.dp))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = page.sceneTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF8C3B22),
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = page.narration,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF1A181D),
                        fontStyle = FontStyle.Italic,
                    )
                }
            }

            // Dynamic Comic Sound Effect
            page.soundEffect?.let { sfx ->
                Text(
                    text = sfx,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.5.sp,
                    ),
                    color = AmberSecondary,
                    modifier = Modifier
                        .align(if (page.moodIndex % 2 == 0) Alignment.CenterEnd else Alignment.CenterStart)
                        .padding(horizontal = 20.dp)
                        .rotate(if (page.moodIndex % 2 == 0) -10f else 8f),
                )
            }

            // Speech Balloon (Bottom)
            page.dialogue?.let { line ->
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        color = Color(0xFFFDFBF6),
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomEnd = 18.dp,
                            bottomStart = 4.dp,
                        ),
                        border = BorderStroke(2.dp, Color(0xFF141318)),
                        modifier = Modifier.fillMaxWidth(0.86f),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            page.speaker?.let { speaker ->
                                Text(
                                    text = speaker,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VermilionPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Text(
                                text = "“$line”",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color(0xFF141318),
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = page.chapterTitle.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFE5DDD0),
                        )
                        Text(
                            text = "${page.pageNumber} / $totalPages",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberSecondary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReaderEndCard(
    chapterNumber: Int,
    hasNextChapter: Boolean,
    onNextChapter: () -> Unit,
    onClose: () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = Color(0xFF1C1B22),
        border = BorderStroke(1.dp, Color(0xFF373542)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.reader_end_of_issue),
                style = MaterialTheme.typography.headlineSmall,
                color = InkOnSurface,
            )
            Text(
                text = stringResource(R.string.reader_sample_notice),
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFBEB7AC),
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(top = 6.dp),
            ) {
                TextButton(onClick = onClose) {
                    Text("Back to Series", color = InkOnSurface)
                }
                if (hasNextChapter) {
                    Surface(
                        color = VermilionPrimary,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .testTag("reader_next_issue_cta")
                            .clickable(onClick = onNextChapter),
                    ) {
                        Text(
                            text = "Read Ch. ${chapterNumber + 1}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF1A0905),
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        )
                    }
                }
            }
        }
    }
}
