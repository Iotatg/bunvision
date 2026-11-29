package dev.bunvision.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Games
import androidx.compose.material.icons.rounded.Hd
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import dev.bunvision.core.data.SourceMode
import dev.bunvision.core.design.Avatar
import dev.bunvision.core.design.BunBlack
import dev.bunvision.core.design.BunCard
import dev.bunvision.core.design.BunGray
import dev.bunvision.core.design.BunGrayFaint
import dev.bunvision.core.design.BunInput
import dev.bunvision.core.design.RedButton
import dev.bunvision.core.design.BunRed
import dev.bunvision.core.design.BunShapes
import dev.bunvision.core.design.BunToggle
import dev.bunvision.core.design.BunWhite
import dev.bunvision.core.design.Hairline
import dev.bunvision.core.design.SettingsRow

@Composable
fun ProfileScreen(
    displayName: String,
    email: String,
    mode: SourceMode,
    sourceLabel: String,
    hasLibrary: Boolean,
    onConnectLibrary: (String, String, String) -> Unit,
    onDisconnectLibrary: () -> Unit,
    autoplayNext: Boolean,
    autoplayPreviews: Boolean,
    onAutoplayNext: (Boolean) -> Unit,
    onAutoplayPreviews: (Boolean) -> Unit,
    onBack: () -> Unit,
    onSignOut: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(BunBlack)
            .statusBarsPadding()
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Cancel",
                style = MaterialTheme.typography.labelMedium,
                color = BunGray,
                modifier = Modifier.clickable(onClick = onBack),
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "Edit Profile",
                style = MaterialTheme.typography.titleMedium,
                color = BunWhite,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "Done",
                style = MaterialTheme.typography.labelMedium,
                color = BunRed,
                modifier = Modifier.clickable(onClick = onBack),
            )
        }

        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box {
                Avatar(url = null, size = 86.dp)
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .size(26.dp)
                        .clip(BunShapes.Pill)
                        .background(BunRed)
                        .border(2.dp, BunBlack, BunShapes.Pill),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.Edit,
                        contentDescription = "Edit avatar",
                        tint = BunWhite,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = displayName,
                style = MaterialTheme.typography.headlineSmall,
                color = BunWhite,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = email.ifBlank { "not signed in" },
                style = MaterialTheme.typography.bodySmall,
                color = BunGrayFaint,
            )
            Spacer(Modifier.height(22.dp))

            SourcePanel(
                sourceLabel = sourceLabel,
                hasLibrary = hasLibrary,
                onConnect = onConnectLibrary,
                onDisconnect = onDisconnectLibrary,
            )

            Spacer(Modifier.height(18.dp))

            SettingsRow(
                icon = Icons.Rounded.Games,
                title = "Game handle",
                subtitle = "Create your game handle",
                onClick = {},
                trailing = { Chevron() },
            )
            SettingsRow(
                icon = Icons.Rounded.Lock,
                title = "Maturity rating",
                subtitle = "No restrictions",
                onClick = {},
                trailing = { Chevron() },
            )
            SettingsRow(
                icon = Icons.Rounded.Language,
                title = "Display language",
                subtitle = "English",
                onClick = {},
                trailing = { Chevron() },
            )
            SettingsRow(
                icon = Icons.Rounded.Subtitles,
                title = "Audio & Subtitles",
                subtitle = "English and English (India)",
                onClick = {},
                trailing = { Chevron() },
            )
            Hairline(Modifier.padding(vertical = 6.dp))
            SettingsRow(
                icon = Icons.Rounded.Hd,
                title = "Autoplay next episode",
                subtitle = "Starts the next episode automatically",
                trailing = { BunToggle(autoplayNext, onAutoplayNext) },
            )
            SettingsRow(
                icon = Icons.Rounded.Hd,
                title = "Autoplay previews",
                subtitle = "Plays a preview while you browse",
                trailing = { BunToggle(autoplayPreviews, onAutoplayPreviews) },
            )
            Hairline(Modifier.padding(vertical = 6.dp))
            SettingsRow(
                icon = Icons.Rounded.Logout,
                title = "Sign out",
                subtitle = "Clears the local profile on this device",
                onClick = onSignOut,
            )

            Spacer(Modifier.height(18.dp))
            Text(
                text = "changes made here apply to all device",
                style = MaterialTheme.typography.bodySmall,
                color = BunGrayFaint,
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Catalogue: $sourceLabel. Bunvision links to sources you are entitled to use; it never hosts or re-uploads media.",
                style = MaterialTheme.typography.bodySmall,
                color = BunGrayFaint,
            )
        }
    }
}

@Composable
private fun Chevron() {
    Icon(
        Icons.Rounded.ChevronRight,
        contentDescription = null,
        tint = BunGray,
        modifier = Modifier.size(18.dp),
    )
}

@Composable
private fun SourcePanel(
    sourceLabel: String,
    hasLibrary: Boolean,
    onConnect: (String, String, String) -> Unit,
    onDisconnect: () -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    var url by remember { mutableStateOf("") }
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }

    Column(
        Modifier
            .fillMaxWidth()
            .clip(BunShapes.Card)
            .background(BunCard)
            .padding(16.dp)
    ) {
        Text(
            text = "Content source",
            style = MaterialTheme.typography.titleSmall,
            color = BunWhite,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (hasLibrary) "Your library is connected." else "Charts only. Connect your own server to play full titles.",
            style = MaterialTheme.typography.bodySmall,
            color = BunGrayFaint,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = sourceLabel,
            style = MaterialTheme.typography.bodySmall,
            color = BunGray,
        )
        Spacer(Modifier.height(12.dp))

        if (hasLibrary) {
            RedButton(text = "Disconnect library", onClick = onDisconnect)
        } else if (!open) {
            RedButton(text = "Connect Jellyfin", onClick = { open = true })
        } else {
            BunInput(
                hint = "http://192.168.1.10:8096",
                value = url,
                onValueChange = { url = it },
                keyboardType = KeyboardType.Uri,
            )
            Spacer(Modifier.height(8.dp))
            BunInput(hint = "Username", value = user, onValueChange = { user = it })
            Spacer(Modifier.height(8.dp))
            BunInput(hint = "Password", value = pass, onValueChange = { pass = it }, secret = true)
            Spacer(Modifier.height(12.dp))
            RedButton(
                text = "Connect",
                onClick = { onConnect(url.trim(), user.trim(), pass) },
            )
        }
    }
}
