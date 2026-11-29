package dev.bunvision.core.design

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.bunvision.core.model.Title
import kotlinx.coroutines.delay

/**
 * The shelf hero: a portrait card with the neighbours peeking in at the edges.
 * Swiping drifts the art and fades the copy, so the rail feels like one strip
 * of film rather than a stack of slides.
 */
@Composable
fun FeaturedPager(
    titles: List<Title>,
    savedIds: Set<String>,
    onPlay: (Title) -> Unit,
    onOpen: (Title) -> Unit,
    onSave: (Title) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (titles.isEmpty()) return
    val pager = rememberPagerState(pageCount = { titles.size })

    LaunchedEffect(titles.size) {
        if (titles.size < 2) return@LaunchedEffect
        while (true) {
            delay(6_500)
            if (!pager.isScrollInProgress) {
                pager.animateScrollToPage((pager.currentPage + 1) % titles.size)
            }
        }
    }

    Column(modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pager,
            contentPadding = PaddingValues(horizontal = 34.dp),
            pageSpacing = 12.dp,
        ) { page ->
            val title = titles[page]
            val offset = (pager.currentPage - page) + pager.currentPageOffsetFraction
            val drift by animateFloatAsState(offset, label = "drift")
            val saved = savedIds.contains(title.id)

            Box(
                Modifier
                    .fillMaxWidth()
                    .height(420.dp)
                    .graphicsLayer {
                        alpha = 1f - (kotlin.math.abs(drift) * 0.55f).coerceAtMost(0.55f)
                        translationX = drift * 26f
                    }
            ) {
                BunImage(
                    url = title.backdropUrl ?: title.posterUrl,
                    contentDescription = title.title,
                    seed = title.id,
                    shape = BunShapes.Card,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationX = drift * size.width * 0.16f
                            scaleX = 1.1f
                            scaleY = 1.1f
                        },
                    scrim = false,
                )
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color(0x33000000),
                                0.45f to Color(0x66000000),
                                0.78f to Color(0xD9000000),
                                1f to Color(0xF2000000),
                            )
                        )
                )

                Column(
                    Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = if (title.kind == dev.bunvision.core.model.TitleKind.SERIES) "SERIES" else "FILM",
                        style = MaterialTheme.typography.labelSmall,
                        color = BunRed,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = title.title,
                        style = MaterialTheme.typography.displaySmall,
                        color = BunWhite,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = title.genres.take(2).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = BunGray,
                        maxLines = 1,
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlineButton(
                            text = "Play",
                            icon = Icons.Rounded.PlayArrow,
                            onClick = { onPlay(title) },
                        )
                        OutlineButton(
                            text = if (saved) "My List" else "My List",
                            icon = if (saved) Icons.Rounded.Check else Icons.Rounded.Add,
                            onClick = { onSave(title) },
                        )
                    }
                }

                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    if (title.score > 0) ScoreBadge(title.score)
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            titles.forEachIndexed { i, _ ->
                val active = pager.currentPage == i
                val w by animateDpAsState(if (active) 18.dp else 5.dp, BunMotion.DoughDp, label = "dot")
                Box(
                    Modifier
                        .padding(horizontal = 2.dp)
                        .width(w)
                        .height(3.dp)
                        .background(if (active) BunRed else Color(0x33FFFFFF), BunShapes.Pill)
                )
            }
        }
    }
}
