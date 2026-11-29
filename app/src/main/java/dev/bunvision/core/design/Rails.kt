package dev.bunvision.core.design

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import dev.bunvision.core.model.Title
import dev.bunvision.core.model.WatchProgress
import kotlinx.coroutines.delay

@Composable
fun PosterRail(
    title: String,
    items: List<Title>,
    onOpen: (Title) -> Unit,
    modifier: Modifier = Modifier,
    progress: Map<String, WatchProgress> = emptyMap(),
    savedIds: Set<String> = emptySet(),
    action: String? = null,
    onAction: (() -> Unit)? = null,
    cardWidth: androidx.compose.ui.unit.Dp = 118.dp,
) {
    if (items.isEmpty()) return
    Column(modifier.fillMaxWidth()) {
        SectionHeader(
            title = title,
            action = action,
            onAction = onAction,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        Spacer(Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            itemsIndexed(items, key = { _, item -> item.id }) { index, item ->
                StaggerIn(index) {
                    PosterCard(
                        title = item,
                        onClick = { onOpen(item) },
                        width = cardWidth,
                        badge = if (item.kind == dev.bunvision.core.model.TitleKind.SERIES) {
                            if (item.episodes.isEmpty()) "Series" else "New Episode"
                        } else null,
                        progress = progress[item.id],
                    )
                }
            }
        }
    }
}

/** Items lift into place once, on first composition. */
@Composable
fun StaggerIn(index: Int, content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay((index.coerceAtMost(7) * BunMotion.StaggerStepMs).toLong())
        visible = true
    }
    val alpha by animateFloatAsState(if (visible) 1f else 0f, tween(320, easing = BunMotion.Glide), label = "a")
    val rise by animateFloatAsState(if (visible) 0f else 18f, tween(380, easing = BunMotion.Glide), label = "y")
    Box(
        Modifier.graphicsLayer {
            this.alpha = alpha
            translationY = rise
        }
    ) {
        content()
    }
}
