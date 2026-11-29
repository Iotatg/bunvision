package dev.bunvision.core.design

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.StarHalf
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest

/* ---------------------------------------------------------------------------
 *  Primitives. Same vocabulary as the reference shot: hairline borders,
 *  8dp buttons, pill chips, one red accent.
 * ------------------------------------------------------------------------- */

@Composable
fun BunPressable(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    scaleDown: Float = 0.97f,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) scaleDown else 1f,
        animationSpec = BunMotion.Dough,
        label = "press",
    )
    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            ),
        content = content,
    )
}

@Composable
fun ShimmerBlock(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = BunShapes.Poster,
) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val shift by transition.animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing)),
        label = "shift",
    )
    Box(
        modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(BunCard, BunCardHi, BunCard),
                    start = Offset(shift * 900f, 0f),
                    end = Offset(shift * 900f + 380f, 380f),
                )
            )
    )
}

/** The primary action: flat red, 8dp radius, Montserrat. */
@Composable
fun RedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    fillWidth: Boolean = false,
    compact: Boolean = false,
) {
    BunPressable(onClick = onClick, modifier = modifier) {
        Row(
            modifier = Modifier
                .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
                .clip(BunShapes.Button)
                .background(BunRed)
                .padding(
                    horizontal = if (compact) 14.dp else 20.dp,
                    vertical = if (compact) 8.dp else 13.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = BunWhite, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(7.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = BunWhite,
                maxLines = 1,
            )
        }
    }
}

/** Outlined action used on top of artwork. */
@Composable
fun OutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    BunPressable(onClick = onClick, modifier = modifier) {
        Row(
            modifier = Modifier
                .clip(BunShapes.Pill)
                .background(Color(0x4D000000))
                .border(1.dp, Color(0x66FFFFFF), BunShapes.Pill)
                .padding(horizontal = 16.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = BunWhite, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(text, style = MaterialTheme.typography.labelMedium, color = BunWhite)
        }
    }
}

/** Series | Films | Categories — active segment is solid white. */
@Composable
fun PillTabs(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        labels.forEachIndexed { index, label ->
            val active = index == selectedIndex
            BunPressable(onClick = { onSelect(index) }) {
                Box(
                    Modifier
                        .clip(BunShapes.Pill)
                        .background(if (active) BunWhite else Color(0x14FFFFFF))
                        .border(1.dp, if (active) BunWhite else Color(0x1FFFFFFF), BunShapes.Pill)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) BunBlack else BunWhite,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/** Chips with an emoji, as in "🍿 Comedy / 🔥 New Arrivals". */
@Composable
fun FilterChip(
    emoji: String,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    BunPressable(onClick = onClick) {
        Row(
            Modifier
                .clip(BunShapes.Pill)
                .background(if (active) BunRed else Color(0x14FFFFFF))
                .border(1.dp, if (active) BunRed else Color(0x1FFFFFFF), BunShapes.Pill)
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(emoji, style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = BunWhite,
                maxLines = 1,
            )
        }
    }
}

/** Gold score badge. Honest label: this is Bunvision's score, not IMDb's. */
@Composable
fun ScoreBadge(score: Double, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(BunShapes.Pill)
            .background(BunGold)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Star, null, tint = Color(0xFF1A1A1A), modifier = Modifier.size(11.dp))
        Spacer(Modifier.width(3.dp))
        Text(
            text = String.format("%.1f", score),
            style = MaterialTheme.typography.labelMedium,
            color = Color(0xFF1A1A1A),
        )
    }
}

@Composable
fun StarsRating(value: Double, modifier: Modifier = Modifier, showValue: Boolean = true) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        repeat(5) { i ->
            val icon = when {
                value >= i + 1 -> Icons.Rounded.Star
                value >= i + 0.5 -> Icons.Rounded.StarHalf
                else -> Icons.Rounded.StarBorder
            }
            Icon(
                icon,
                contentDescription = null,
                tint = BunGold,
                modifier = Modifier.size(15.dp),
            )
        }
        if (showValue) {
            Spacer(Modifier.width(6.dp))
            Text(
                text = String.format("%.1f", value),
                style = MaterialTheme.typography.labelMedium,
                color = BunWhite,
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    action: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = BunWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (action != null) {
            Text(
                text = action,
                style = MaterialTheme.typography.labelMedium,
                color = BunGray,
                modifier = Modifier
                    .clip(BunShapes.Pill)
                    .clickable { onAction?.invoke() }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
fun IconCircle(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 34.dp,
    background: Color = Color(0x1FFFFFFF),
    tint: Color = BunWhite,
) {
    BunPressable(onClick = onClick, modifier = modifier) {
        Box(
            Modifier
                .size(size)
                .clip(CircleShape)
                .background(background),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription, tint = tint, modifier = Modifier.size(size * 0.46f))
        }
    }
}

@Composable
fun BunToggle(checked: Boolean, onChange: (Boolean) -> Unit) {
    Switch(
        checked = checked,
        onCheckedChange = onChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = BunWhite,
            checkedTrackColor = BunRed,
            uncheckedThumbColor = BunGray,
            uncheckedTrackColor = BunCardHi,
            uncheckedBorderColor = Color.Transparent,
        ),
    )
}

@Composable
fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = BunGray, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = BunWhite)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = BunGrayDim)
        }
        if (trailing != null) trailing()
    }
}

@Composable
fun Hairline(modifier: Modifier = Modifier, color: Color = BunLineSoft) {
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(color)
    )
}

@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String = "Search",
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(BunShapes.Field)
            .background(BunCard)
            .border(1.dp, BunLineSoft, BunShapes.Field)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Rounded.Search,
            contentDescription = null,
            tint = BunGrayDim,
            modifier = Modifier.size(17.dp),
        )
        Spacer(Modifier.width(9.dp))
        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(hint, style = MaterialTheme.typography.bodyMedium, color = BunGrayFaint)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = BunWhite),
                cursorBrush = SolidColor(BunRed),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun Avatar(
    url: String?,
    size: Dp,
    modifier: Modifier = Modifier,
    ring: Boolean = false,
    label: String = "BV",
) {
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(BunCardHi)
            .then(if (ring) Modifier.border(1.dp, Color(0x33FFFFFF), CircleShape) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        if (url.isNullOrBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = BunGray,
            )
        } else {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(androidx.compose.ui.platform.LocalContext.current)
                    .data(url)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                loading = { ShimmerBlock(Modifier.matchParentSize(), RoundedCornerShape(50)) },
            )
        }
    }
}

/**
 * Shared single-line input. Same shell as the sign-in fields so the two
 * screens can't drift apart.
 */
@Composable
fun BunInput(
    hint: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    keyboardType: androidx.compose.ui.text.input.KeyboardType =
        androidx.compose.ui.text.input.KeyboardType.Text,
    secret: Boolean = false,
) {
    Box(
        modifier
            .fillMaxWidth()
            .clip(BunShapes.Field)
            .background(BunCard)
            .border(1.dp, BunLineSoft, BunShapes.Field)
            .padding(horizontal = 14.dp, vertical = 13.dp),
    ) {
        if (value.isEmpty()) {
            Text(hint, style = MaterialTheme.typography.bodyMedium, color = BunGrayFaint)
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = BunWhite),
            cursorBrush = androidx.compose.ui.graphics.SolidColor(BunRed),
            visualTransformation = if (secret) {
                androidx.compose.ui.text.input.PasswordVisualTransformation()
            } else {
                androidx.compose.ui.text.input.VisualTransformation.None
            },
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = androidx.compose.ui.text.input.ImeAction.Done,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
