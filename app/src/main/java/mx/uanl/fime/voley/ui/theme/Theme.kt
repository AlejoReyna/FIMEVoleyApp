package mx.uanl.fime.voley.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object CasinoColors {
    val BgObsidian = Color(0xFF080C14)
    val BgDeep = Color(0xFF0E1422)
    val SurfaceCard = Color(0xFF141C2E)
    val SurfaceElevated = Color(0xFF1C263D)
    val BorderSubtle = Color(0xFF283552)

    // FIME / Sportsbook neon accents
    val FimeNeon = Color(0xFF00E676)
    val FimeForest = Color(0xFF008751)
    val UanlGold = Color(0xFFFFB300)
    val CyanElectric = Color(0xFF00D4FF)
    val LiveCrimson = Color(0xFFFF3B5C)
    val PurpleVip = Color(0xFF9C4DFF)

    val TextPrimary = Color(0xFFF3F6FC)
    val TextSecondary = Color(0xFF94A3B8)
    val TextMuted = Color(0xFF64748B)

    // Court colors (sportsbook live-tracker aesthetic)
    val CourtOuter = Color(0xFF0B1F1A)
    val CourtInnerFime = Color(0xFF0E3A2C)
    val CourtInnerOpp = Color(0xFF192742)
    val CourtLine = Color(0xCCFFFFFF)
}

private val DarkSportsbookColorScheme = darkColorScheme(
    primary = CasinoColors.FimeNeon,
    onPrimary = Color(0xFF042112),
    secondary = CasinoColors.UanlGold,
    onSecondary = Color(0xFF1F1600),
    tertiary = CasinoColors.CyanElectric,
    onTertiary = Color(0xFF001E29),
    background = CasinoColors.BgObsidian,
    onBackground = CasinoColors.TextPrimary,
    surface = CasinoColors.SurfaceCard,
    onSurface = CasinoColors.TextPrimary,
    surfaceVariant = CasinoColors.SurfaceElevated,
    onSurfaceVariant = CasinoColors.TextSecondary,
    error = CasinoColors.LiveCrimson,
    outline = CasinoColors.BorderSubtle
)

@Composable
fun FimeVoleyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkSportsbookColorScheme,
        content = content
    )
}
