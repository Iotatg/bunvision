package dev.bunvision.feature.player

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import dev.bunvision.core.design.BunBlack
import dev.bunvision.core.design.BunGray
import dev.bunvision.core.design.BunGrayDim
import dev.bunvision.core.design.BunRed
import dev.bunvision.core.design.BunShapes
import dev.bunvision.core.design.BunWhite
import dev.bunvision.core.design.IconCircle
import dev.bunvision.core.model.Episode
import dev.bunvision.core.model.Title
import kotlinx.coroutines.delay

@Composable
fun PlayerScreen(
    title: Title,
    episode: Episode?,
    resolveUrl: suspend (Title, Episode?) -> String?,
    onBack: () -> Unit,
    onProgress: (Long, Long) -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current

    var streamUrl by remember(title.id, episode?.id) { mutableStateOf<String?>(null) }
    var resolved by remember(title.id, episode?.id) { mutableStateOf(false) }
    var position by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    var playing by remember { mutableStateOf(true) }
    var buffering by remember { mutableStateOf(true) }
    var muted by remember { mutableStateOf(false) }
    var speed by remember { mutableStateOf(1f) }
    var controlsVisible by remember { mutableStateOf(true) }
    var scrubbing by remember { mutableStateOf(false) }
    var scrubValue by remember { mutableStateOf(0f) }

    val exo = remember { ExoPlayer.Builder(context).build().apply { setHandleAudioBecomingNoisy(true) } }

    LaunchedEffect(title.id, episode?.id) {
        streamUrl = resolveUrl(title, episode)
        resolved = true
    }

    LaunchedEffect(streamUrl) {
        val url = streamUrl ?: return@LaunchedEffect
        exo.setMediaItem(MediaItem.fromUri(url))
        exo.prepare()
        exo.playWhenReady = true
    }

    DisposableEffect(Unit) {
        val window = context.findActivity()?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller?.hide(WindowInsetsCompat.Type.systemBars())
        onDispose {
            onProgress(exo.currentPosition, exo.duration.coerceAtLeast(0L))
            controller?.show(WindowInsetsCompat.Type.systemBars())
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            exo.release()
        }
    }

    LaunchedEffect(exo) {
        while (true) {
            if (!scrubbing) {
                position = exo.currentPosition.coerceAtLeast(0L)
                scrubValue = position.toFloat()
            }
            duration = exo.duration.coerceAtLeast(0L)
            playing = exo.isPlaying
            buffering = exo.playbackState == Player.STATE_BUFFERING
            delay(320)
        }
    }

    LaunchedEffect(controlsVisible, playing, buffering) {
        if (controlsVisible) {
            delay(3_400)
            controlsVisible = false
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(BunBlack)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { controlsVisible = !controlsVisible }
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exo
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    setShutterBackgroundColor(android.graphics.Color.BLACK)
                }
            },
            modifier = Modifier.fillMaxSize(),
        )

        if (resolved && streamUrl == null) {
            Column(
                Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("Nothing to play here", style = MaterialTheme.typography.headlineSmall, color = BunWhite)
                Spacer(Modifier.height(6.dp))
                Text(
                    "This title has no stream on the current source.",
                    style = MaterialTheme.typography.bodySmall,
                    color = BunGrayDim,
                )
                Spacer(Modifier.height(16.dp))
                IconCircle(
                    icon = Icons.Rounded.Close,
                    contentDescription = "Close",
                    onClick = onBack,
                    size = 40.dp,
                )
            }
        }

        if (buffering && streamUrl != null) {
            CircularProgressIndicator(
                color = BunRed,
                strokeWidth = 2.dp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(34.dp),
            )
        }

        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color(0xB3000000),
                            0.28f to Color(0x00000000),
                            0.72f to Color(0x00000000),
                            1f to Color(0xCC000000),
                        )
                    )
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconCircle(
                        icon = Icons.Rounded.Close,
                        contentDescription = "Close",
                        onClick = onBack,
                        background = Color(0x33FFFFFF),
                        size = 34.dp,
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = title.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = BunWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = episode?.let { "S${it.season} E${it.number} · ${it.title}" }
                                ?: "${title.year ?: ""}  ·  ${title.source.uppercase()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = BunGray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Column(
                    Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    RailIcon(Icons.Rounded.Download, "Download") {}
                    RailIcon(Icons.Rounded.Lock, "Lock") {}
                    RailIcon(Icons.Rounded.Speed, "${speed}x") {
                        speed = when (speed) {
                            1f -> 1.25f
                            1.25f -> 1.5f
                            1.5f -> 2f
                            else -> 1f
                        }
                        exo.setPlaybackSpeed(speed)
                    }
                    RailIcon(Icons.Rounded.Cast, "Cast") {}
                    RailIcon(
                        icon = if (muted) Icons.AutoMirrored.Rounded.VolumeOff
                        else Icons.AutoMirrored.Rounded.VolumeUp,
                        label = if (muted) "Muted" else "Sound",
                    ) {
                        muted = !muted
                        exo.volume = if (muted) 0f else 1f
                    }
                }

                Box(
                    Modifier
                        .align(Alignment.Center)
                        .size(66.dp)
                        .clip(BunShapes.Pill)
                        .background(Color(0x33FFFFFF))
                        .clickable {
                            if (exo.isPlaying) exo.pause() else exo.play()
                            controlsVisible = true
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (playing) "Pause" else "Play",
                        tint = BunWhite,
                        modifier = Modifier.size(30.dp),
                    )
                }

                Column(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Slider(
                        value = if (duration > 0) scrubValue.coerceIn(0f, duration.toFloat()) else 0f,
                        onValueChange = {
                            scrubbing = true
                            scrubValue = it
                        },
                        onValueChangeFinished = {
                            exo.seekTo(scrubValue.toLong())
                            scrubbing = false
                        },
                        valueRange = 0f..(duration.coerceAtLeast(1L)).toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = BunRed,
                            activeTrackColor = BunRed,
                            inactiveTrackColor = Color(0x4DFFFFFF),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(20.dp),
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = formatTime(if (scrubbing) scrubValue.toLong() else position),
                            style = MaterialTheme.typography.labelMedium,
                            color = BunWhite,
                        )
                        Text(
                            text = "  /  " + formatTime(duration),
                            style = MaterialTheme.typography.labelMedium,
                            color = BunGrayDim,
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = "HD",
                            style = MaterialTheme.typography.labelSmall,
                            color = BunWhite,
                            modifier = Modifier
                                .clip(BunShapes.Pill)
                                .background(Color(0x33FFFFFF))
                                .padding(horizontal = 9.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RailIcon(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(38.dp)
                .clip(BunShapes.Pill)
                .background(Color(0x33000000))
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = label, tint = BunWhite, modifier = Modifier.size(17.dp))
        }
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = BunGray,
            maxLines = 1,
        )
    }
}

private fun formatTime(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val total = ms / 1000
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return if (h > 0) "$h:${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}"
    else "$m:${s.toString().padStart(2, '0')}"
}

private fun Context.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}
