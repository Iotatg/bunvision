package dev.bunvision.core.design

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.bunvision.R

/* ---------------------------------------------------------------------------
 *  Bunvision — editorial black & red
 *  Layout language implemented from the "OTT Platform" shot by Hansraj Gurjar
 *  (dribbble.com/shots/26837553). Pure black ground, one signal colour, and
 *  type that does the work: Montserrat for structure, Raleway for reading.
 * ------------------------------------------------------------------------- */

val BunBlack = Color(0xFF000000)
val BunSurface = Color(0xFF0D0D0D)
val BunCard = Color(0xFF141414)
val BunCardHi = Color(0xFF1C1C1C)
val BunLine = Color(0xFF2A2A2A)
val BunLineSoft = Color(0xFF1E1E1E)

val BunWhite = Color(0xFFFFFFFF)
val BunGray = Color(0xFF9B9B9B)
val BunGrayDim = Color(0xFF6A6A6A)
val BunGrayFaint = Color(0xFF474747)

val BunRed = Color(0xFFFF5F4A)
val BunRedDeep = Color(0xFFD9412D)
val BunGold = Color(0xFFF5C518)

private val BunScheme = darkColorScheme(
    primary = BunRed,
    onPrimary = BunWhite,
    secondary = BunRed,
    onSecondary = BunWhite,
    background = BunBlack,
    onBackground = BunWhite,
    surface = BunBlack,
    onSurface = BunWhite,
    surfaceVariant = BunCard,
    onSurfaceVariant = BunGray,
    outline = BunLine,
    scrim = Color(0xCC000000),
)

/* ------------------------------------------------------------------ motion */

object BunMotion {
    /** Buttons, chips, presses. Crisp with a hint of overshoot. */
    val Dough = spring<Float>(dampingRatio = 0.7f, stiffness = 520f)
    val DoughDp = spring<androidx.compose.ui.unit.Dp>(dampingRatio = 0.7f, stiffness = 520f)

    /** Sheets and route changes. */
    val Settle = spring<Float>(dampingRatio = 0.92f, stiffness = 240f)

    val Glide: Easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
    val Exit: Easing = CubicBezierEasing(0.4f, 0f, 1f, 0.6f)

    val Enter = tween<Float>(durationMillis = 420, easing = Glide)
    val Fade = tween<Float>(durationMillis = 220, easing = Glide)
    val ScreenIn = tween<Float>(durationMillis = 340, easing = Glide)

    const val StaggerStepMs = 40
}

/* -------------------------------------------------------------------- type */

val Montserrat = FontFamily(
    Font(R.font.montserrat_regular, FontWeight.Normal),
    Font(R.font.montserrat_medium, FontWeight.Medium),
    Font(R.font.montserrat_semibold, FontWeight.SemiBold),
    Font(R.font.montserrat_bold, FontWeight.Bold),
    Font(R.font.montserrat_extrabold, FontWeight.ExtraBold),
)

val Raleway = FontFamily(
    Font(R.font.raleway_regular, FontWeight.Normal),
    Font(R.font.raleway_medium, FontWeight.Medium),
    Font(R.font.raleway_semibold, FontWeight.SemiBold),
    Font(R.font.raleway_bold, FontWeight.Bold),
)

val BunTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = Montserrat,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 34.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.8).sp,
    ),
    displayMedium = TextStyle(
        fontFamily = Montserrat,
        fontWeight = FontWeight.Bold,
        fontSize = 27.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.5).sp,
    ),
    displaySmall = TextStyle(
        fontFamily = Montserrat,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 27.sp,
        letterSpacing = (-0.3).sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = Montserrat,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 31.sp,
        letterSpacing = (-0.4).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = Montserrat,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.2).sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = Montserrat,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = Montserrat,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 21.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = Montserrat,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 19.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = Montserrat,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.5.sp,
        lineHeight = 17.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = Raleway,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.1.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = Raleway,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.1.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = Raleway,
        fontWeight = FontWeight.Normal,
        fontSize = 11.5.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.15.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = Montserrat,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = Montserrat,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.3.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = Montserrat,
        fontWeight = FontWeight.SemiBold,
        fontSize = 9.sp,
        lineHeight = 12.sp,
        letterSpacing = 0.9.sp,
    ),
)

object BunShapes {
    val Poster = RoundedCornerShape(10.dp)
    val Card = RoundedCornerShape(12.dp)
    val Sheet = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
    val Button = RoundedCornerShape(8.dp)
    val Field = RoundedCornerShape(8.dp)
    val Pill = RoundedCornerShape(percent = 50)
}

@Composable
fun BunvisionTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BunScheme,
        typography = BunTypography,
        shapes = Shapes(
            extraSmall = RoundedCornerShape(6.dp),
            small = RoundedCornerShape(8.dp),
            medium = RoundedCornerShape(12.dp),
            large = RoundedCornerShape(18.dp),
            extraLarge = RoundedCornerShape(24.dp),
        ),
        content = content,
    )
}
