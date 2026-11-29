package dev.bunvision.feature.auth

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mail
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import dev.bunvision.core.design.BunBlack
import dev.bunvision.core.design.BunCard
import dev.bunvision.core.design.BunGray
import dev.bunvision.core.design.BunGrayDim
import dev.bunvision.core.design.BunGrayFaint
import dev.bunvision.core.design.BunLineSoft
import dev.bunvision.core.design.BunRed
import dev.bunvision.core.design.BunShapes
import dev.bunvision.core.design.BunWhite
import dev.bunvision.core.design.BunWordmark
import dev.bunvision.core.design.RedButton

@Composable
fun SignInScreen(onSignIn: (String) -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Box(
        Modifier
            .fillMaxSize()
            .background(BunBlack)
    ) {
        // Warm red bloom at the bottom, like light spill from a screen.
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0x33FF5F4A), Color(0x0AFF5F4A), Color.Transparent),
                        radius = 900f,
                    )
                )
        )

        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(96.dp))
            BunWordmark(markSize = 30.dp, fontSize = 26)
            Spacer(Modifier.height(44.dp))
            Text(
                text = "Let's Sign In",
                style = MaterialTheme.typography.displayMedium,
                color = BunWhite,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo",
                style = MaterialTheme.typography.bodySmall,
                color = BunGrayDim,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
            Spacer(Modifier.height(28.dp))

            AuthField(
                icon = Icons.Rounded.Mail,
                hint = "example@gmail.com",
                value = email,
                onValueChange = { email = it },
                keyboardType = KeyboardType.Email,
            )
            Spacer(Modifier.height(10.dp))
            AuthField(
                icon = Icons.Rounded.Lock,
                hint = "Password",
                value = password,
                onValueChange = { password = it },
                keyboardType = KeyboardType.Password,
                secret = true,
            )

            Spacer(Modifier.height(22.dp))
            RedButton(
                text = "Sign In",
                onClick = { onSignIn(email) },
                fillWidth = true,
            )

            Spacer(Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Don't have an account? ",
                    style = MaterialTheme.typography.bodySmall,
                    color = BunGray,
                )
                Text(
                    text = "Register",
                    style = MaterialTheme.typography.bodySmall,
                    color = BunRed,
                    modifier = Modifier
                        .clip(BunShapes.Pill)
                        .clickable { onSignIn(email) }
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                )
            }

            Spacer(Modifier.height(40.dp))
            Text(
                text = "Local profile only. Nothing leaves this device — there is no account server.",
                style = MaterialTheme.typography.bodySmall,
                color = BunGrayFaint,
                modifier = Modifier.padding(horizontal = 18.dp),
            )
            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun AuthField(
    icon: ImageVector,
    hint: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
    secret: Boolean = false,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(BunShapes.Field)
            .background(BunCard)
            .border(1.dp, BunLineSoft, BunShapes.Field)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start,
    ) {
        Icon(icon, null, tint = BunGrayDim, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(10.dp))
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
                visualTransformation = if (secret) PasswordVisualTransformation() else VisualTransformation.None,
                keyboardOptions = KeyboardOptions(
                    keyboardType = keyboardType,
                    imeAction = ImeAction.Done,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
