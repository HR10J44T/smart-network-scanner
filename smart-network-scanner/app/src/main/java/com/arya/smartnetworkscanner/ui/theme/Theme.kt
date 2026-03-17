package com.arya.smartnetworkscanner.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val HackerScheme = darkColorScheme(
    primary = MatrixGreen,
    secondary = NeonGreen,
    tertiary = RiskMedium,
    background = TerminalBlack,
    surface = PanelBlack,
    onPrimary = TerminalBlack,
    onSecondary = TerminalBlack,
    onBackground = NeonGreen,
    onSurface = NeonGreen,
)

@Composable
fun SmartNetworkScannerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HackerScheme,
        typography = Typography,
        content = content
    )
}
