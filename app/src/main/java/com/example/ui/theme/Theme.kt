package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val BoxControlColorScheme = darkColorScheme(
  primary = ElectricCyan,
  onPrimary = ObsidianDeep,
  primaryContainer = ElectricCyanContainer,
  onPrimaryContainer = ElectricCyan,
  secondary = AmberGold,
  onSecondary = ObsidianDeep,
  secondaryContainer = AmberGoldContainer,
  onSecondaryContainer = AmberGold,
  tertiary = EmeraldMint,
  onTertiary = ObsidianDeep,
  tertiaryContainer = EmeraldContainer,
  onTertiaryContainer = EmeraldMint,
  background = ObsidianBg,
  onBackground = TextPrimary,
  surface = SlateSurface,
  onSurface = TextPrimary,
  surfaceVariant = CarbonElevated,
  onSurfaceVariant = TextSecondary,
  outline = BorderSubtle,
  error = CrimsonAlert,
  onError = Color.White,
)

private val BoxControlShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(24.dp),
)

@Composable
fun BoxControlTheme(
  useMalayalamFont: Boolean = true,
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = BoxControlColorScheme,
    typography = boxControlTypography(useMalayalamFont = useMalayalamFont),
    shapes = BoxControlShapes,
    content = content,
  )
}
