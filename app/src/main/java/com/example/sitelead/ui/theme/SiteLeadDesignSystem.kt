package com.example.sitelead.ui.theme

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
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.sitelead.R

object SiteLeadColors {
    val Primary = Color(0xFF004AC6)
    val PrimaryContainer = Color(0xFF2563EB)
    val Secondary = Color(0xFF495C95)
    val Background = Color(0xFFF5F7FB)
    val Surface = Color(0xFFFFFFFF)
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

object SiteLeadSpacing {
    val x1 = 4.dp
    val x2 = 8.dp
    val x3 = 12.dp
    val x4 = 16.dp
}

private val SiteLeadTypography = Typography(
    displayLarge = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 44.sp, letterSpacing = (-0.25).sp),
    displayMedium = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 36.sp),
    displaySmall = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 32.sp),
    headlineLarge = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 32.sp),
    headlineMedium = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 28.sp),
    headlineSmall = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 26.sp),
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
            primary = Color(0xFF9DBBFF),
            onPrimary = Color(0xFF082B70),
            primaryContainer = Color(0xFF2563EB),
            onPrimaryContainer = Color(0xFFEEEFFF),
            secondary = Color(0xFFB4C5FF),
            onSecondary = Color(0xFF182D63),
            secondaryContainer = Color(0xFF33467E),
            onSecondaryContainer = Color(0xFFA4B6F5),
            background = Color(0xFF10141E),
            onBackground = Color(0xFFE1E2ED),
            surface = Color(0xFF1A2130),
            onSurface = Color(0xFFE1E2ED),
            surfaceVariant = Color(0xFF303B50),
            onSurfaceVariant = Color(0xFFC4CCDC),
            outline = Color(0xFF8793A8),
            outlineVariant = Color(0xFF3A465B),
            error = Color(0xFFFFB4AB),
            errorContainer = Color(0xFF93000A),
            onErrorContainer = Color(0xFFFFDAD6)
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
            background = SiteLeadColors.Background,
            onBackground = SiteLeadColors.OnSurface,
            surface = SiteLeadColors.Surface,
            onSurface = SiteLeadColors.OnSurface,
            surfaceVariant = Color(0xFFDFE1F4),
            onSurfaceVariant = SiteLeadColors.OnSurfaceVariant,
            outline = SiteLeadColors.Outline,
            outlineVariant = SiteLeadColors.OutlineVariant,
            error = SiteLeadColors.Error,
            errorContainer = SiteLeadColors.ErrorContainer,
            onErrorContainer = SiteLeadColors.OnErrorContainer
        )
    }
    MaterialTheme(colorScheme = colors, typography = SiteLeadTypography, content = content)
}
