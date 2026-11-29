package dev.bunvision.core.design

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Article
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.bunvision.feature.BunTab

private val tabIcons = mapOf(
    BunTab.HOME to Icons.Rounded.Home,
    BunTab.NEWS to Icons.Rounded.Article,
    BunTab.LAUGHS to Icons.Rounded.Mood,
    BunTab.DOWNLOADS to Icons.Rounded.Download,
)

/**
 * Flat, four-item bar with the label under the icon. Active state is the red
 * accent plus a short red underline — no pill, no floating bar.
 */
@Composable
fun BunBottomBar(
    selected: BunTab,
    onSelect: (BunTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxWidth()
            .background(BunBlack)
    ) {
        Hairline(color = BunLineSoft)
        Row(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(top = 9.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BunTab.entries.forEach { tab ->
                TabItem(
                    tab = tab,
                    active = tab == selected,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelect(tab) },
                )
            }
        }
    }
}

@Composable
private fun TabItem(
    tab: BunTab,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val tint by animateColorAsState(
        targetValue = if (active) BunRed else BunGrayDim,
        animationSpec = tween(180),
        label = "tint",
    )
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = tabIcons.getValue(tab),
            contentDescription = tab.label,
            tint = tint,
            modifier = Modifier.size(19.dp),
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = tab.label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            maxLines = 1,
        )
        Spacer(Modifier.height(4.dp))
        Spacer(
            Modifier
                .width(if (active) 14.dp else 0.dp)
                .height(2.dp)
                .background(if (active) BunRed else Color.Transparent)
        )
    }
}
