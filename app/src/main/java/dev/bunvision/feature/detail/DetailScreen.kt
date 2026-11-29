package dev.bunvision.feature.detail

import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.bunvision.core.design.BunBlack
import dev.bunvision.core.design.BunGray
import dev.bunvision.core.design.BunGrayDim
import dev.bunvision.core.design.BunImage
import dev.bunvision.core.design.BunRed
import dev.bunvision.core.design.BunShapes
import dev.bunvision.core.design.BunWhite
import dev.bunvision.core.design.CastAvatar
import dev.bunvision.core.design.EpisodeRow
import dev.bunvision.core.design.Hairline
import dev.bunvision.core.design.IconCircle
import dev.bunvision.core.design.PosterRail
import dev.bunvision.core.design.RedButton
import dev.bunvision.core.design.ScoreBadge
import dev.bunvision.core.design.SectionHeader
import dev.bunvision.core.design.StarsRating
import dev.bunvision.core.model.Episode
import dev.bunvision.core.model.Title
import dev.bunvision.core.model.WatchProgress

@Composable
fun DetailScreen(
    title: Title,
    saved: Boolean,
    progress: WatchProgress?,
    related: List<Title>,
    sourceLabel: String,
    onBack: () -> Unit,
    onPlay: () -> Unit,
    onPlayEpisode: (Episode) -> Unit,
    onOpen: (Title) -> Unit,
    onSave: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Box(
        Modifier
            .fillMaxSize()
            .background(BunBlack)
    ) {
        LazyColumn(contentPadding = PaddingValues(bottom = 30.dp)) {
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(430.dp)
                ) {
                    BunImage(
                        url = title.backdropUrl ?: title.posterUrl,
                        contentDescription = title.title,
                        seed = title.id,
                        shape = RoundedCornerShape(0.dp),
                        modifier = Modifier.fillMaxSize(),
                        scrim = false,
                    )
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to Color(0x66000000),
                                    0.4f to Color(0x33000000),
                                    0.75f to Color(0xCC000000),
                                    1f to BunBlack,
                                )
                            )
                    )

                    Column(
                        Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 20.dp)
                    ) {
                        if (title.score > 0) {
                            ScoreBadge(title.score)
                            Spacer(Modifier.height(10.dp))
                        }
                        Text(
                            text = title.title,
                            style = MaterialTheme.typography.displaySmall,
                            color = BunWhite,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (title.score > 0) {
                            Spacer(Modifier.height(8.dp))
                            StarsRating(value = (title.score / 2.0).coerceIn(0.0, 5.0))
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = title.metaLine,
                            style = MaterialTheme.typography.bodySmall,
                            color = BunGray,
                        )
                    }
                }
            }

            item {
                Column(Modifier.padding(horizontal = 20.dp)) {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = title.synopsis,
                        style = MaterialTheme.typography.bodyMedium,
                        color = BunGray,
                        maxLines = if (expanded) Int.MAX_VALUE else 4,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.animateContentSize(),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (expanded) "Read less" else "Read more",
                        style = MaterialTheme.typography.labelMedium,
                        color = BunRed,
                        modifier = Modifier
                            .clickable { expanded = !expanded }
                            .padding(vertical = 4.dp),
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RedButton(
                            text = when {
                                progress != null && progress.fraction > 0.02f -> "Resume"
                                !title.owned && title.playable -> "Play Trailer"
                                !title.playable -> "No Source"
                                else -> "Play"
                            },
                            icon = Icons.Rounded.PlayArrow,
                            onClick = onPlay,
                        )
                        Spacer(Modifier.width(16.dp))
                        IconCircle(
                            icon = if (saved) Icons.Rounded.Check else Icons.Rounded.Add,
                            contentDescription = "My List",
                            onClick = onSave,
                            background = Color.Transparent,
                            tint = BunWhite,
                            size = 30.dp,
                        )
                        Spacer(Modifier.width(16.dp))
                        IconCircle(
                            icon = Icons.Rounded.Download,
                            contentDescription = "Download",
                            onClick = {},
                            background = Color.Transparent,
                            tint = BunWhite,
                            size = 30.dp,
                        )
                    }
                    if (!title.owned) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = if (title.playable) {
                                "Plays the official trailer. Connect your own library in Profile to watch the full title."
                            } else {
                                "No source connected for this title yet. Add your library in Profile."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = BunGrayDim,
                        )
                    }
                }
            }

            if (title.cast.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(26.dp))
                    SectionHeader(
                        title = "Cast",
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                    Spacer(Modifier.height(12.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        items(title.cast) { person ->
                            CastAvatar(name = person, role = "Actor", url = null)
                        }
                    }
                }
            }

            if (title.episodes.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(26.dp))
                    SectionHeader(
                        title = "Episodes",
                        action = title.episodeCount.toString(),
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                    Spacer(Modifier.height(12.dp))
                    Column(
                        Modifier.padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        title.episodes.take(8).forEach { episode ->
                            Box(Modifier.clickable { onPlayEpisode(episode) }) {
                                EpisodeRow(
                                    number = episode.number,
                                    title = episode.title,
                                    runtime = episode.runtimeMinutes?.let { "$it min" }.orEmpty(),
                                    onClick = { onPlayEpisode(episode) },
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(24.dp))
                Hairline(Modifier.padding(horizontal = 20.dp))
                Spacer(Modifier.height(14.dp))
                Column(Modifier.padding(horizontal = 20.dp)) {
                    Text(
                        text = "Plays from $sourceLabel",
                        style = MaterialTheme.typography.bodySmall,
                        color = BunGrayDim,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (title.kind == dev.bunvision.core.model.TitleKind.SERIES) {
                            "Series · ${title.episodeCount} episodes in this source"
                        } else {
                            "Film · ${title.runtimeLabel}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = BunGrayDim,
                    )
                }
            }

            if (related.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(24.dp))
                    PosterRail(
                        title = "Trending",
                        items = related,
                        onOpen = onOpen,
                    )
                }
            }
        }

        Row(
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconCircle(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                onClick = onBack,
                background = Color(0x66000000),
            )
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .background(Color(0x66000000), BunShapes.Pill)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = title.source.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = BunWhite,
                )
            }
        }
    }
}
