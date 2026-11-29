package dev.bunvision.feature.laughs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.bunvision.core.design.BunBlack
import dev.bunvision.core.design.BunGrayDim
import dev.bunvision.core.design.BunWhite
import dev.bunvision.core.design.FilterChip
import dev.bunvision.core.design.PosterCard
import dev.bunvision.core.design.SearchField
import dev.bunvision.core.model.Title
import dev.bunvision.feature.BunUiState

/**
 * Fast Laughs doubles as search: chips filter the shelf, typing filters
 * everything. Same three-column poster grid either way.
 */
@Composable
fun LaughsScreen(
    state: BunUiState,
    laughs: List<Title>,
    all: List<Title>,
    onQuery: (String) -> Unit,
    onOpen: (Title) -> Unit,
) {
    var chip by remember { mutableIntStateOf(0) }
    val searching = state.query.isNotBlank()

    val items = when {
        searching -> state.results
        chip == 0 -> laughs
        chip == 1 -> all.sortedByDescending { it.year ?: 0 }.take(18)
        else -> all.filter { it.kind == dev.bunvision.core.model.TitleKind.SERIES || it.episodes.isNotEmpty() }
            .ifEmpty { all }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(BunBlack)
            .statusBarsPadding()
    ) {
        Text(
            text = "Fast Laughs",
            style = MaterialTheme.typography.headlineLarge,
            color = BunWhite,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 12.dp),
        )
        SearchField(
            value = state.query,
            onValueChange = onQuery,
            hint = "Search films, series, people",
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        Spacer(Modifier.height(14.dp))
        if (!searching) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item { FilterChip("🍿", "Comedy", chip == 0) { chip = 0 } }
                item { FilterChip("🔥", "New Arrivals", chip == 1) { chip = 1 } }
                item { FilterChip("📺", "Web Series", chip == 2) { chip = 2 } }
            }
        } else {
            Text(
                text = if (state.searching) "Searching…" else "${state.results.size} results",
                style = MaterialTheme.typography.labelMedium,
                color = BunGrayDim,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
        Spacer(Modifier.height(14.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 26.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            items(items, key = { it.id }) { title ->
                PosterCard(
                    title = title,
                    onClick = { onOpen(title) },
                    width = null,
                )
            }
        }
    }
}
