package com.gboarddev.ui.theme

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File

/**
 * Loads Pixel system variable fonts (/product/fonts/GoogleSansFlex-Regular.ttf
 * and GoogleSans-Regular.ttf) matching LiveMedia's typography approach, with
 * clean fallback to FontFamily.SansSerif on non-Pixel devices.
 */
@OptIn(ExperimentalTextApi::class)
@Composable
fun rememberPixelFontFamily(): FontFamily {
    return remember {
        val flexFile = File("/product/fonts/GoogleSansFlex-Regular.ttf")
        val sansFile = File("/product/fonts/GoogleSans-Regular.ttf")
        when {
            flexFile.exists() -> FontFamily(
                Font(
                    file = flexFile,
                    weight = FontWeight.Normal,
                    variationSettings = FontVariation.Settings(
                        FontVariation.weight(400)
                    )
                ),
                Font(
                    file = flexFile,
                    weight = FontWeight.Medium,
                    variationSettings = FontVariation.Settings(
                        FontVariation.weight(520)
                    )
                ),
                Font(
                    file = flexFile,
                    weight = FontWeight.SemiBold,
                    variationSettings = FontVariation.Settings(
                        FontVariation.weight(620)
                    )
                ),
                Font(
                    file = flexFile,
                    weight = FontWeight.Bold,
                    variationSettings = FontVariation.Settings(
                        FontVariation.weight(720)
                    )
                )
            )
            sansFile.exists() -> FontFamily(
                Font(file = sansFile, weight = FontWeight.Normal),
                Font(file = sansFile, weight = FontWeight.Medium),
                Font(file = sansFile, weight = FontWeight.SemiBold),
                Font(file = sansFile, weight = FontWeight.Bold)
            )
            else -> FontFamily.SansSerif
        }
    }
}

private fun buildExpressiveTypography(fontFamily: FontFamily): Typography {
    return Typography(
        displaySmall = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 32.sp,
            lineHeight = 38.sp,
            letterSpacing = (-0.4).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 26.sp,
            lineHeight = 32.sp,
            letterSpacing = (-0.2).sp
        ),
        titleLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            lineHeight = 26.sp
        ),
        titleMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            lineHeight = 22.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 22.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 19.sp
        ),
        labelLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            lineHeight = 18.sp
        ),
        labelMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 15.sp
        )
    )
}

private val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun GboardDevTheme(
    darkTheme: Boolean = androidx.compose.foundation.isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && darkTheme ->
            dynamicDarkColorScheme(context)
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !darkTheme ->
            dynamicLightColorScheme(context)
        darkTheme -> darkColorScheme()
        else -> lightColorScheme()
    }

    val pixelFont = rememberPixelFontFamily()
    val typography = remember(pixelFont) { buildExpressiveTypography(pixelFont) }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = ExpressiveShapes,
        content = content
    )
}
