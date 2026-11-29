package dev.bunvision.feature.downloads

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.bunvision.core.design.BunBlack
import dev.bunvision.core.design.BunCard
import dev.bunvision.core.design.BunGray
import dev.bunvision.core.design.BunGrayDim
import dev.bunvision.core.design.BunGrayFaint
import dev.bunvision.core.design.BunRed
import dev.bunvision.core.design.BunToggle
import dev.bunvision.core.design.BunWhite
import dev.bunvision.core.design.Hairline
import dev.bunvision.core.design.PosterCard
import dev.bunvision.core.design.SectionHeader
import dev.bunvision.core.model.Title

@Composable
fun DownloadsScreen(
    saved: List<Title>,
    inProgress: List<Title>,
    smartDownloads: Boolean,
    onSmartDownloads: (Boolean) -> Unit,
    onOpen: (Title) -> Unit,
) {
    val rows = (inProgress + saved).distinctBy { it.id }

    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(BunBlack)
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 26.dp),
    ) {
        item {
            Text(
                text = "Downloads",
                style = MaterialTheme.typography.headlineLarge,
                color = BunWhite,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 16.dp),
            )
        }
        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Rounded.Download,
                    contentDescription = null,
                    tint = BunWhite,
                    modifier = Modifier.size(19.dp),
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Smart Downloads",
                        style = MaterialTheme.typography.titleMedium,
                        color = BunWhite,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "This profile currently has no TV programmes or films they've downloaded for themselves.",
                        style = MaterialTheme.typography.bodySmall,
                        color = BunGrayDim,
                    )
                }
                Spacer(Modifier.width(12.dp))
                BunToggle(checked = smartDownloads, onChange = onSmartDownloads)
            }
        }
        item {
            Spacer(Modifier.height(16.dp))
            Hairline(Modifier.padding(horizontal = 20.dp))
            Spacer(Modifier.height(18.dp))
            SectionHeader(
                title = "Downloads for you",
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            Spacer(Modifier.height(10.dp))
        }
        if (rows.isEmpty()) {
            item {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "Nothing here yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = BunWhite,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Save a title with My List and it will appear here, ready to stream.",
                        style = MaterialTheme.typography.bodySmall,
                        color = BunGrayFaint,
                    )
                }
            }
        } else {
            items(rows, key = { it.id }) { title ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { onOpen(title) }
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PosterCard(title = title, onClick = { onOpen(title) }, width = 54.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = title.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = BunWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = if (title.kind == dev.bunvision.core.model.TitleKind.SERIES) {
                                "Series · ${title.episodeCount} episodes"
                            } else {
                                "Film · ${title.runtimeLabel}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = BunGray,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "Ready to stream",
                            style = MaterialTheme.typography.bodySmall,
                            color = BunRed,
                        )
                    }
                    Icon(
                        Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = BunGrayDim,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
        item {
            Spacer(Modifier.height(20.dp))
            Text(
                text = "changes made here apply to all device",
                style = MaterialTheme.typography.bodySmall,
                color = BunGrayFaint,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
    }
}
