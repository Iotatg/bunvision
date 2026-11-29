package dev.bunvision.core.design

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import dev.bunvision.core.model.Title
import dev.bunvision.core.model.WatchProgress

/* ---------------------------------------------------------------------------
 *  Artwork
 *  Posters are 2:3, 10dp corners, no shadow. Badges sit inside the art the way
 *  they do in the reference: small pills, never covering the title area.
 * ------------------------------------------------------------------------- */

private val Fallbacks = listOf(
    Color(0xFF2A1210),
    Color(0xFF101A22),
    Color(0xFF1B1424),
    Color(0xFF231A0F),
    Color(0xFF12201A),
)

@Composable
fun BunImage(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = BunShapes.Poster,
    seed: String = "",
    scrim: Boolean = true,
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(Fallbacks[(seed.hashCode() and 0x7FFFFFFF) % Fallbacks.size])
    ) {
        if (url.isNullOrBlank()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = seed.take(2).uppercase().ifBlank { "BV" },
                    style = MaterialTheme.typography.displayMedium,
                    color = Color(0x26FFFFFF),
                )
            }
        } else {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(androidx.compose.ui.platform.LocalContext.current)
                    .data(url)
                    .crossfade(200)
                    .build(),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = { ShimmerBlock(Modifier.fillMaxSize(), RoundedCornerShape(0.dp)) },
                error = { ShimmerBlock(Modifier.fillMaxSize(), RoundedCornerShape(0.dp)) },
            )
            if (scrim) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.6f to Color.Transparent,
                                1f to Color(0x99000000),
                            )
                        )
                )
            }
        }
    }
}

@Composable
fun PosterCard(
    title: Title,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    width: Dp? = 118.dp,
    badge: String? = null,
    progress: WatchProgress? = null,
    showTitle: Boolean = false,
) {
    Column(modifier = if (width == null) modifier.fillMaxWidth() else modifier.width(width)) {
        BunPressable(onClick = onClick) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.68f)
            ) {
                BunImage(
                    url = title.posterUrl,
                    contentDescription = title.title,
                    seed = title.id,
                    modifier = Modifier.fillMaxSize(),
                )
                if (badge != null) {
                    Box(
                        Modifier
                            .align(Alignment.BottomStart)
                            .padding(7.dp)
                            .clip(BunShapes.Pill)
                            .background(if (badge.startsWith("New")) BunRed else BunWhite)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (badge.startsWith("New")) BunWhite else BunBlack,
                        )
                    }
                }
                if (progress != null && progress.fraction > 0.01f) {
                    Box(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(Color(0x33FFFFFF))
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(progress.fraction)
                                .fillMaxSize()
                                .background(BunRed)
                        )
                    }
                }
            }
        }
        if (showTitle) {
            Spacer(Modifier.height(7.dp))
            Text(
                text = title.title,
                style = MaterialTheme.typography.titleSmall,
                color = BunWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = title.year?.toString().orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = BunGrayDim,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun CastAvatar(
    name: String,
    role: String,
    url: String?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.width(72.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Avatar(
            url = url,
            size = 56.dp,
            label = name.split(" ")
                .filter { it.isNotBlank() }
                .take(2)
                .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                .joinToString(""),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.titleSmall,
            color = BunWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = role,
            style = MaterialTheme.typography.bodySmall,
            color = BunGrayDim,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun EpisodeRow(
    number: Int,
    title: String,
    runtime: String,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(BunShapes.Card)
            .background(BunCard)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(30.dp)
                .clip(BunShapes.Pill)
                .background(Color(0x14FFFFFF)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = number.toString().padStart(2, '0'),
                style = MaterialTheme.typography.labelMedium,
                color = BunWhite,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = BunWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (runtime.isNotBlank()) {
                Text(runtime, style = MaterialTheme.typography.bodySmall, color = BunGrayDim)
            }
        }
        Text(
            text = "Play",
            style = MaterialTheme.typography.labelMedium,
            color = BunRed,
            modifier = Modifier
                .clip(BunShapes.Pill)
                .background(Color(0x1AFF5F4A))
                .padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}
