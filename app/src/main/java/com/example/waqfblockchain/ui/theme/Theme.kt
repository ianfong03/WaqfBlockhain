package com.example.waqfblockchain.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = Green80,
    secondary = GreenGrey80,
    tertiary = Teal80,
    background = BackgroundDark,
    surface = SurfaceDark
)

private val LightColorScheme = lightColorScheme(
    primary = Green40,
    secondary = GreenGrey40,
    tertiary = Teal40,
    background = BackgroundLight,
    surface = SurfaceLight
)

data class WaqfGradients(
    val primaryBackground: Brush,
    val adminBackground: Brush,
    val trusteeBackground: Brush,
    val donorBackground: Brush,
    val beneficiaryBackground: Brush,
    val goldAccent: Brush,
    val cardGradient: Brush
)

private val LightGradients = WaqfGradients(
    primaryBackground = Brush.verticalGradient(
        colors = listOf(
            GradientGreenStart.copy(alpha = 0.1f),
            GradientGreenEnd.copy(alpha = 0.05f),
            Color.White
        )
    ),
    adminBackground = Brush.verticalGradient(
        colors = listOf(
            AdminColorDark.copy(alpha = 0.15f),
            AdminColorLight.copy(alpha = 0.05f),
            Color.White
        )
    ),
    trusteeBackground = Brush.verticalGradient(
        colors = listOf(
            TrusteeColorDark.copy(alpha = 0.15f),
            TrusteeColorLight.copy(alpha = 0.05f),
            Color.White
        )
    ),
    donorBackground = Brush.verticalGradient(
        colors = listOf(
            DonorColorDark.copy(alpha = 0.15f),
            DonorColorLight.copy(alpha = 0.05f),
            Color.White
        )
    ),
    beneficiaryBackground = Brush.verticalGradient(
        colors = listOf(
            BeneficiaryColorDark.copy(alpha = 0.15f),
            BeneficiaryColorLight.copy(alpha = 0.05f),
            Color.White
        )
    ),
    goldAccent = Brush.horizontalGradient(
        colors = listOf(IslamicGoldDark, IslamicGold, IslamicGoldLight)
    ),
    cardGradient = Brush.verticalGradient(
        colors = listOf(CardElevatedLight, CardBackgroundLight)
    )
)

private val DarkGradients = WaqfGradients(
    primaryBackground = Brush.verticalGradient(
        colors = listOf(
            GradientGreenStart.copy(alpha = 0.2f),
            GradientGreenEnd.copy(alpha = 0.1f),
            BackgroundDark
        )
    ),
    adminBackground = Brush.verticalGradient(
        colors = listOf(
            AdminColorDark.copy(alpha = 0.25f),
            AdminColorLight.copy(alpha = 0.1f),
            BackgroundDark
        )
    ),
    trusteeBackground = Brush.verticalGradient(
        colors = listOf(
            TrusteeColorDark.copy(alpha = 0.25f),
            TrusteeColorLight.copy(alpha = 0.1f),
            BackgroundDark
        )
    ),
    donorBackground = Brush.verticalGradient(
        colors = listOf(
            DonorColorDark.copy(alpha = 0.25f),
            DonorColorLight.copy(alpha = 0.1f),
            BackgroundDark
        )
    ),
    beneficiaryBackground = Brush.verticalGradient(
        colors = listOf(
            BeneficiaryColorDark.copy(alpha = 0.25f),
            BeneficiaryColorLight.copy(alpha = 0.1f),
            BackgroundDark
        )
    ),
    goldAccent = Brush.horizontalGradient(
        colors = listOf(IslamicGoldDark, IslamicGold, IslamicGoldLight)
    ),
    cardGradient = Brush.verticalGradient(
        colors = listOf(CardElevatedDark, CardBackgroundDark)
    )
)

val LocalWaqfGradients = staticCompositionLocalOf { LightGradients }

object WaqfTheme {
    val gradients: WaqfGradients
        @Composable
        get() = LocalWaqfGradients.current
}

@Composable
fun WaqfBlockchainTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val gradients = if (darkTheme) DarkGradients else LightGradients

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalWaqfGradients provides gradients) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
