package com.example.sitelead.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sitelead.R

/**
 * Native Compose tokens mirrored from docs/docs/stitch/sitelead_design_system.md.
 * Keep presentation tokens independent from Room/business rules.
 */
object SiteLeadColors {
    val Primary = Color(0xFF004AC6)
    val PrimaryContainer = Color(0xFF2563EB)
    val Secondary = Color(0xFF495C95)
    val Background = Color(0xFFF5F7FB)
    val Surface = Color(0xFFFAF8FF)
    val SurfaceLowest = Color(0xFFFFFFFF)
    val SurfaceLow = Color(0xFFF3F3FE)
    val SurfaceContainer = Color(0xFFEDEDF9)
    val SurfaceHigh = Color(0xFFE7E7F3)
    val OnSurface = Color(0xFF191B23)
    val OnSurfaceVariant = Color(0xFF434655)
    val Outline = Color(0xFF737686)
    val OutlineVariant = Color(0xFFC3C6D7)
    val Success = Color(0xFF16A34A)
    val SuccessContainer = Color(0xFFDCFCE7)
    val OnSuccessContainer = Color(0xFF166534)
    val Warning = Color(0xFFD97706)
    val WarningContainer = Color(0xFFFEF3C7)
    val OnWarningContainer = Color(0xFF92400E)
    val Info = Color(0xFF0284C7)
    val InfoContainer = Color(0xFFE0F2FE)
    val OnInfoContainer = Color(0xFF075985)
    val Error = Color(0xFFBA1A1A)
    val ErrorContainer = Color(0xFFFFDAD6)
    val OnErrorContainer = Color(0xFF93000A)
    val DarkBackground = Color(0xFF11131B)
    val DarkSurface = Color(0xFF11131B)
    val DarkSurfaceLowest = Color(0xFF0C0E16)
    val DarkSurfaceLow = Color(0xFF191B23)
    val DarkSurfaceContainer = Color(0xFF1D1F27)
    val DarkSurfaceHigh = Color(0xFF282A32)
    val DarkSurfaceHighest = Color(0xFF32343D)
    val DarkOnSurface = Color(0xFFE1E2ED)
    val DarkOnSurfaceVariant = Color(0xFFC3C6D7)
    val DarkOutline = Color(0xFF8D90A0)
    val DarkOutlineVariant = Color(0xFF434655)
}

private val Cairo = FontFamily(
    Font(R.font.cairo_variable, FontWeight.Normal),
    Font(R.font.cairo_variable, FontWeight.Bold)
)
private val PlexArabic = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold)
)
val SiteLeadNumberFont = FontFamily(Font(R.font.red_hat_mono_variable, FontWeight.Medium))

val SiteLeadCardShape = RoundedCornerShape(16.dp)
val SiteLeadInnerShape = RoundedCornerShape(12.dp)

object SiteLeadSpacing {
    val x1 = 4.dp
    val x2 = 8.dp
    val x3 = 12.dp
    val x4 = 16.dp
    val x6 = 24.dp
    val section = 32.dp
    val pageMargin = 16.dp
}

private val SiteLeadTypography = Typography(
    displayLarge = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 44.sp, letterSpacing = (-0.25).sp),
    displayMedium = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 36.sp),
    displaySmall = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 32.sp),
    headlineLarge = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 32.sp),
    headlineMedium = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 28.sp),
    headlineSmall = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 28.sp),
    titleLarge = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 24.sp),
    titleSmall = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = PlexArabic, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = PlexArabic, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = PlexArabic, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontFamily = PlexArabic, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = PlexArabic, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontFamily = PlexArabic, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 16.sp)
)

@Composable
fun SiteLeadTheme(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    val colors = if (darkTheme) {
        darkColorScheme(
            primary = Color(0xFFB4C5FF),
            onPrimary = Color(0xFF002A78),
            primaryContainer = SiteLeadColors.PrimaryContainer,
            onPrimaryContainer = Color(0xFFEEEFFF),
            secondary = Color(0xFFB4C5FF),
            onSecondary = Color(0xFF182D63),
            secondaryContainer = Color(0xFF33467E),
            onSecondaryContainer = Color(0xFFA4B6F5),
            tertiary = Color(0xFFFFB596),
            onTertiary = Color(0xFF581E00),
            tertiaryContainer = Color(0xFFBC4800),
            onTertiaryContainer = Color(0xFFFFEDE6),
            background = SiteLeadColors.DarkBackground,
            onBackground = SiteLeadColors.DarkOnSurface,
            surface = SiteLeadColors.DarkSurface,
            onSurface = SiteLeadColors.DarkOnSurface,
            surfaceVariant = Color(0xFF434655),
            onSurfaceVariant = SiteLeadColors.DarkOnSurfaceVariant,
            outline = SiteLeadColors.DarkOutline,
            outlineVariant = SiteLeadColors.DarkOutlineVariant,
            error = Color(0xFFFFB4AB),
            onError = Color(0xFF690005),
            errorContainer = Color(0xFF93000A),
            onErrorContainer = Color(0xFFFFDAD6),
            inverseSurface = SiteLeadColors.DarkOnSurface,
            inverseOnSurface = Color(0xFF2E3039),
            inversePrimary = Color(0xFF0053DB)
        )
    } else {
        lightColorScheme(
            primary = SiteLeadColors.Primary,
            onPrimary = Color.White,
            primaryContainer = SiteLeadColors.PrimaryContainer,
            onPrimaryContainer = Color(0xFFEEEFFF),
            secondary = SiteLeadColors.Secondary,
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFACBFFF),
            onSecondaryContainer = Color(0xFF394C84),
            tertiary = Color(0xFF943700),
            onTertiary = Color.White,
            tertiaryContainer = Color(0xFFBC4800),
            onTertiaryContainer = Color(0xFFFFEDE6),
            error = SiteLeadColors.Error,
            onError = Color.White,
            errorContainer = SiteLeadColors.ErrorContainer,
            onErrorContainer = SiteLeadColors.OnErrorContainer,
            background = SiteLeadColors.Background,
            onBackground = SiteLeadColors.OnSurface,
            surface = SiteLeadColors.Surface,
            onSurface = SiteLeadColors.OnSurface,
            surfaceVariant = Color(0xFFDFE1F4),
            onSurfaceVariant = SiteLeadColors.OnSurfaceVariant,
            outline = SiteLeadColors.Outline,
            outlineVariant = SiteLeadColors.OutlineVariant,
            inverseSurface = Color(0xFF2E3039),
            inverseOnSurface = Color(0xFFF0F0FB),
            inversePrimary = Color(0xFFB4C5FF)
        )
    }
    MaterialTheme(colorScheme = colors, typography = SiteLeadTypography, content = content)
}
