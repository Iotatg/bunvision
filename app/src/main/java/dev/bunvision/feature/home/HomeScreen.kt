package dev.bunvision.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.bunvision.core.design.Avatar
import dev.bunvision.core.design.BunBlack
import dev.bunvision.core.design.BunCard
import dev.bunvision.core.design.BunGray
import dev.bunvision.core.design.BunGrayDim
import dev.bunvision.core.design.BunLineSoft
import dev.bunvision.core.design.BunRed
import dev.bunvision.core.design.BunShapes
import dev.bunvision.core.design.BunWhite
import dev.bunvision.core.design.FeaturedPager
import dev.bunvision.core.design.IconCircle
import dev.bunvision.core.design.PillTabs
import dev.bunvision.core.design.PosterCard
import dev.bunvision.core.design.PosterRail
import dev.bunvision.core.design.SectionHeader
import dev.bunvision.core.design.StaggerIn
import dev.bunvision.core.model.Title
import dev.bunvision.feature.BunUiState

@Composable
fun HomeScreen(
    state: BunUiState,
    films: List<Title>,
    series: List<Title>,
    featuredFilms: List<Title>,
    featuredSeries: List<Title>,
    genres: List<String>,
    onOpen: (Title) -> Unit,
    onPlay: (Title) -> Unit,
    onSave: (Title) -> Unit,
    onProfile: () -> Unit,
    onSearch: () -> Unit,
    onHomeTab: (Int) -> Unit,
    onCategory: (String?) -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(BunBlack)
            .statusBarsPadding()
    ) {
        HomeHeader(onProfile = onProfile, onSearch = onSearch)
        PillTabs(
            labels = listOf("Series", "Films", "Categories"),
            selectedIndex = state.homeTab,
            onSelect = onHomeTab,
            modifier = Modifier.padding(start = 20.dp, top = 4.dp, bottom = 14.dp),
        )

        when (state.homeTab) {
            1 -> FilmsTab(
                state = state,
                films = films,
                featured = featuredFilms,
                onOpen = onOpen,
                onPlay = onPlay,
                onSave = onSave,
            )

            0 -> SeriesTab(
                state = state,
                series = series,
                featured = featuredSeries,
                onOpen = onOpen,
                onPlay = onPlay,
                onSave = onSave,
            )

            else -> CategoriesTab(
                genres = genres,
                selected = state.category,
                titles = if (state.category != null) films.filter { t ->
                    t.genres.any { it.equals(state.category, true) }
                } else emptyList(),
                onCategory = onCategory,
                onOpen = onOpen,
            )
        }
    }
}

@Composable
private fun HomeHeader(onProfile: () -> Unit, onSearch: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 14.dp, top = 10.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(6.dp)
                    .background(BunRed, BunShapes.Pill)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "BUNVISION",
                style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.6.sp),
                color = BunWhite,
            )
        }
        Spacer(Modifier.weight(1f))
        IconCircle(
            icon = Icons.Rounded.Cast,
            contentDescription = "Cast",
            onClick = {},
            background = Color.Transparent,
            tint = BunGray,
        )
        IconCircle(
            icon = Icons.Rounded.Search,
            contentDescription = "Search",
            onClick = onSearch,
            background = Color.Transparent,
            tint = BunWhite,
        )
        Spacer(Modifier.width(6.dp))
        Box(Modifier.clickable(onClick = onProfile)) {
            Avatar(url = null, size = 30.dp, ring = true)
        }
    }
}

@Composable
private fun FilmsTab(
    state: BunUiState,
    films: List<Title>,
    featured: List<Title>,
    onOpen: (Title) -> Unit,
    onPlay: (Title) -> Unit,
    onSave: (Title) -> Unit,
) {
    LazyColumn(contentPadding = PaddingValues(bottom = 26.dp)) {
        item {
            FeaturedPager(
                titles = featured,
                savedIds = state.myList.map { it.id }.toSet(),
                onPlay = onPlay,
                onOpen = onOpen,
                onSave = onSave,
            )
        }
        item { Spacer(Modifier.height(22.dp)) }
        if (state.continueWatching.isNotEmpty()) {
            item {
                PosterRail(
                    title = "Continue watching",
                    items = state.continueWatching,
                    onOpen = onOpen,
                    progress = state.progress,
                )
                Spacer(Modifier.height(22.dp))
            }
        }
        item {
            PosterRail(
                title = "Trending now",
                items = films.take(10),
                onOpen = onOpen,
                progress = state.progress,
                action = "See all",
            )
            Spacer(Modifier.height(22.dp))
        }
        item {
            PosterRail(
                title = "New in the archive",
                items = films.sortedByDescending { it.year ?: 0 }.take(10),
                onOpen = onOpen,
                progress = state.progress,
            )
            Spacer(Modifier.height(22.dp))
        }
        item {
            PosterRail(
                title = "Because you watched noir",
                items = films.filter { t ->
                    t.genres.any { it in setOf("Noir", "Thriller", "Crime") }
                }.take(10),
                onOpen = onOpen,
                progress = state.progress,
            )
        }
    }
}

@Composable
private fun SeriesTab(
    state: BunUiState,
    series: List<Title>,
    featured: List<Title>,
    onOpen: (Title) -> Unit,
    onPlay: (Title) -> Unit,
    onSave: (Title) -> Unit,
) {
    LazyColumn(contentPadding = PaddingValues(bottom = 26.dp)) {
        item {
            FeaturedPager(
                titles = featured,
                savedIds = state.myList.map { it.id }.toSet(),
                onPlay = onPlay,
                onOpen = onOpen,
                onSave = onSave,
            )
        }
        item { Spacer(Modifier.height(22.dp)) }
        item {
            PosterRail(
                title = "Series",
                items = series,
                onOpen = onOpen,
                progress = state.progress,
                action = "See all",
            )
            Spacer(Modifier.height(22.dp))
        }
        item {
            Column(Modifier.padding(horizontal = 20.dp)) {
                SectionHeader(title = "Episodes you missed")
                Spacer(Modifier.height(12.dp))
                series.flatMap { show -> show.episodes.map { show to it } }
                    .take(4)
                    .forEach { (show, episode) ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                                .clip(BunShapes.Card)
                                .background(BunCard)
                                .clickable { onOpen(show) }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PosterCard(title = show, onClick = { onOpen(show) }, width = 52.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = show.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = BunWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = "S${episode.season} E${episode.number} · ${episode.title}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BunGrayDim,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
            }
        }
    }
}

@Composable
private fun CategoriesTab(
    genres: List<String>,
    selected: String?,
    titles: List<Title>,
    onCategory: (String?) -> Unit,
    onOpen: (Title) -> Unit,
) {
    LazyColumn(contentPadding = PaddingValues(bottom = 26.dp)) {
        item {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height((((genres.size + 1) / 2) * 98).dp),
                userScrollEnabled = false,
            ) {
                gridItems(genres) { genre ->
                    CategoryTile(
                        genre = genre,
                        active = genre == selected,
                        onClick = { onCategory(if (genre == selected) null else genre) },
                    )
                }
            }
        }
        if (selected != null) {
            item {
                Spacer(Modifier.height(22.dp))
                SectionHeader(
                    title = selected,
                    action = "Clear",
                    onAction = { onCategory(null) },
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                Spacer(Modifier.height(6.dp))
            }
            items(titles, key = { it.id }) { title ->
                StaggerIn(0) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onOpen(title) }
                            .padding(horizontal = 20.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        PosterCard(title = title, onClick = { onOpen(title) }, width = 58.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = title.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = BunWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = title.metaLine,
                                style = MaterialTheme.typography.bodySmall,
                                color = BunGrayDim,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryTile(genre: String, active: Boolean, onClick: () -> Unit) {
    val tints = listOf(
        Color(0xFF3A1512), Color(0xFF10202A), Color(0xFF231535),
        Color(0xFF2B2110), Color(0xFF13251D), Color(0xFF2A1020),
    )
    val tint = tints[(genre.hashCode() and 0x7FFFFFFF) % tints.size]
    Box(
        Modifier
            .fillMaxWidth()
            .height(88.dp)
            .clip(BunShapes.Card)
            .background(Brush.linearGradient(listOf(tint, BunCard)))
            .border(1.dp, if (active) BunRed else BunLineSoft, BunShapes.Card)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.BottomStart,
    ) {
        Text(
            text = genre,
            style = MaterialTheme.typography.titleMedium,
            color = BunWhite,
            modifier = Modifier.padding(12.dp),
        )
    }
}
