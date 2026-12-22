package app.altsquad.moltenmaps.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.expressiveLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Immutable
data class MoltenMapColors(
    val routeCar: Color,
    val routeWalk: Color,
    val routeBike: Color,
    val routeTransit: Color,
    val pinDefault: Color,
    val pinSaved: Color,
    val trackRecording: Color,
    val trackSaved: Color,
    val speedWarning: Color,
    val speedOverLimit: Color,
    val mapBackground: Color,
    val mapPark: Color,
    val mapWater: Color,
    val mapBuilding: Color,
    val mapRoadMinor: Color,
    val mapRoadMajor: Color,
    val mapContour: Color,
    val mapSubwayLine: Color,
)

private val MoltenMapColorsLight = MoltenMapColors(
    routeCar = Color(0xFF1A73E8),
    routeWalk = Color(0xFF1E8E3E),
    routeBike = Color(0xFF00897B),
    routeTransit = Color(0xFF7B1FA2),
    pinDefault = Color(0xFFC5221F),
    pinSaved = Color(0xFFE37400),
    trackRecording = Color(0xFFD93025),
    trackSaved = Color(0xFF6D4C41),
    speedWarning = Color(0xFFE37400),
    speedOverLimit = Color(0xFFB3261E),
    mapBackground = Color(0xFFF3EFE6),
    mapPark = Color(0xFFD4E6C3),
    mapWater = Color(0xFFB6D9F2),
    mapBuilding = Color(0xFFE5DFD3),
    mapRoadMinor = Color(0xFFFFFFFF),
    mapRoadMajor = Color(0xFFFFE59E),
    mapContour = Color(0xFFCCBFA8),
    mapSubwayLine = Color(0xFF8E24AA),
)

private val MoltenMapColorsDark = MoltenMapColors(
    routeCar = Color(0xFF6BA7FF),
    routeWalk = Color(0xFF6DD58C),
    routeBike = Color(0xFF4FD1C5),
    routeTransit = Color(0xFFCF9FFF),
    pinDefault = Color(0xFFFF6B6B),
    pinSaved = Color(0xFFFFB74D),
    trackRecording = Color(0xFFFF5252),
    trackSaved = Color(0xFFBCAAA4),
    speedWarning = Color(0xFFFFB74D),
    speedOverLimit = Color(0xFFF2B8B5),
    mapBackground = Color(0xFF171A1E),
    mapPark = Color(0xFF1E2D24),
    mapWater = Color(0xFF15293A),
    mapBuilding = Color(0xFF21262D),
    mapRoadMinor = Color(0xFF2D333B),
    mapRoadMajor = Color(0xFF4A422B),
    mapContour = Color(0xFF2E3339),
    mapSubwayLine = Color(0xFFCE93D8),
)

val LocalMoltenMapColors = staticCompositionLocalOf { MoltenMapColorsLight }

private val MoltenDarkFallbackScheme = darkColorScheme(
    primary = Color(0xFFFFB59A),
    onPrimary = Color(0xFF561F09),
    primaryContainer = Color(0xFF73351C),
    onPrimaryContainer = Color(0xFFFFDBCE),
    secondary = Color(0xFFE7BDB0),
    onSecondary = Color(0xFF442A20),
    secondaryContainer = Color(0xFF5D4035),
    onSecondaryContainer = Color(0xFFFFDBCE),
    tertiary = Color(0xFFD5C68E),
    onTertiary = Color(0xFF393005),
    tertiaryContainer = Color(0xFF50461A),
    onTertiaryContainer = Color(0xFFF2E2A8),
    background = Color(0xFF151211),
    onBackground = Color(0xFFEDE0DC),
    surface = Color(0xFF151211),
    onSurface = Color(0xFFEDE0DC),
    surfaceContainerLowest = Color(0xFF100D0C),
    surfaceContainerLow = Color(0xFF1E1A18),
    surfaceContainer = Color(0xFF221E1C),
    surfaceContainerHigh = Color(0xFF2D2826),
    surfaceContainerHighest = Color(0xFF383330),
    onSurfaceVariant = Color(0xFFD8C2BA),
)

object MoltenRadii {
    val SearchCapsule = 28.dp
    val FloatingNavCapsule = 32.dp
    val SheetTop = 28.dp
    val SegmentOuter = 24.dp
    val SegmentInner = 6.dp
    val SegmentGap = 2.dp
    val Card = 24.dp
    val ActionButton = 20.dp
}

val MoltenShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

val MoltenTypography = Typography(
    displayMedium = TextStyle(fontSize = 40.sp, lineHeight = 46.sp, fontWeight = FontWeight.SemiBold),
    headlineSmall = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = TextStyle(fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium),
    titleSmall = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium),
)

fun segmentedShape(index: Int, count: Int): RoundedCornerShape {
    return when {
        count <= 1 -> RoundedCornerShape(MoltenRadii.SegmentOuter)
        index == 0 -> RoundedCornerShape(
            topStart = MoltenRadii.SegmentOuter,
            topEnd = MoltenRadii.SegmentOuter,
            bottomStart = MoltenRadii.SegmentInner,
            bottomEnd = MoltenRadii.SegmentInner,
        )
        index == count - 1 -> RoundedCornerShape(
            topStart = MoltenRadii.SegmentInner,
            topEnd = MoltenRadii.SegmentInner,
            bottomStart = MoltenRadii.SegmentOuter,
            bottomEnd = MoltenRadii.SegmentOuter,
        )
        else -> RoundedCornerShape(MoltenRadii.SegmentInner)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MoltenMapsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    amoledMode: Boolean = false,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val baseScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> MoltenDarkFallbackScheme
        else -> expressiveLightColorScheme().copy(
            primary = Color(0xFF964928),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFFFDBCE),
            onPrimaryContainer = Color(0xFF361001),
            tertiary = Color(0xFF695E2F),
            tertiaryContainer = Color(0xFFF2E2A8),
            onTertiaryContainer = Color(0xFF211B00),
        )
    }

    val colorScheme = if (darkTheme && amoledMode) {
        baseScheme.copy(
            background = Color.Black,
            surface = Color.Black,
            surfaceContainerLowest = Color.Black,
            surfaceContainerLow = Color(0xFF0A0A0C),
            surfaceContainer = Color(0xFF121215),
            surfaceContainerHigh = Color(0xFF1A1B1F),
            surfaceContainerHighest = Color(0xFF25262C),
        )
    } else {
        baseScheme
    }

    val mapColors = if (darkTheme) {
        if (amoledMode) MoltenMapColorsDark.copy(mapBackground = Color(0xFF0D0F12)) else MoltenMapColorsDark
    } else {
        MoltenMapColorsLight
    }

    CompositionLocalProvider(LocalMoltenMapColors provides mapColors) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            shapes = MoltenShapes,
            typography = MoltenTypography,
            motionScheme = MotionScheme.expressive(),
            content = content,
        )
    }
}
