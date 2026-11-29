package dev.bunvision.feature.news

import androidx.compose.foundation.background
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.bunvision.core.design.BunBlack
import dev.bunvision.core.design.BunGrayDim
import dev.bunvision.core.design.BunWhite
import dev.bunvision.core.design.FilterChip
import dev.bunvision.core.design.PosterCard
import dev.bunvision.core.design.RedButton
import dev.bunvision.core.model.Title

@Composable
fun NewsScreen(
    items: List<Title>,
    onOpen: (Title) -> Unit,
) {
    var chip by remember { mutableIntStateOf(0) }
    val filtered = when (chip) {
        0 -> items.sortedByDescending { it.year ?: 0 }
        else -> items.filter { t -> t.score >= 7.0 }.sortedByDescending { it.score }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(BunBlack)
            .statusBarsPadding()
    ) {
        Text(
            text = "News And Trends",
            style = MaterialTheme.typography.headlineLarge,
            color = BunWhite,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 14.dp),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                FilterChip("📅", "Coming Soon", chip == 0) { chip = 0 }
            }
            item {
                FilterChip("🔥", "Everyone's Watching", chip == 1) { chip = 1 }
            }
        }
        Spacer(Modifier.height(16.dp))
        LazyColumn(contentPadding = PaddingValues(bottom = 26.dp)) {
            items(filtered, key = { it.id }) { title ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    PosterCard(
                        title = title,
                        onClick = { onOpen(title) },
                        width = 76.dp,
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = title.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = BunWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = title.synopsis.ifBlank { title.tagline },
                            style = MaterialTheme.typography.bodySmall,
                            color = BunGrayDim,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(10.dp))
                        RedButton(
                            text = "Read More",
                            onClick = { onOpen(title) },
                            compact = true,
                        )
                    }
                }
            }
            item {
                Box(Modifier.height(10.dp))
            }
        }
    }
}
