package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import com.example.data.model.AfcNodeId

@Immutable
data class PyLineSemanticColors(
  val lineGold: Color,
  val fareMedia: Color,
  val fareGate: Color,
  val tvm: Color,
  val stationComputer: Color,
  val centralSystem: Color,
  val diagramCanvasBg: Color,
  val diagramGrid: Color,
  val sampleBadgeBg: Color,
  val sampleBadgeFg: Color,
  val simSuccessBg: Color,
  val simSuccessFg: Color,
) {
  fun nodeColor(id: AfcNodeId): Color = when (id) {
    AfcNodeId.FARE_MEDIA -> fareMedia
    AfcNodeId.FARE_GATE -> fareGate
    AfcNodeId.TVM -> tvm
    AfcNodeId.STATION_COMPUTER -> stationComputer
    AfcNodeId.CENTRAL_SYSTEM -> centralSystem
  }
}

private val LightSemanticColors = PyLineSemanticColors(
  lineGold = LightLineGold,
  fareMedia = LightFareMediaColor,
  fareGate = LightFareGateColor,
  tvm = LightTvmColor,
  stationComputer = LightStationCompColor,
  centralSystem = LightCentralSysColor,
  diagramCanvasBg = LightDiagramCanvasBg,
  diagramGrid = LightDiagramGrid,
  sampleBadgeBg = LightSampleBadgeBg,
  sampleBadgeFg = LightSampleBadgeFg,
  simSuccessBg = LightSimSuccessBg,
  simSuccessFg = LightSimSuccessFg,
)

private val DarkSemanticColors = PyLineSemanticColors(
  lineGold = DarkLineGold,
  fareMedia = DarkFareMediaColor,
  fareGate = DarkFareGateColor,
  tvm = DarkTvmColor,
  stationComputer = DarkStationCompColor,
  centralSystem = DarkCentralSysColor,
  diagramCanvasBg = DarkDiagramCanvasBg,
  diagramGrid = DarkDiagramGrid,
  sampleBadgeBg = DarkSampleBadgeBg,
  sampleBadgeFg = DarkSampleBadgeFg,
  simSuccessBg = DarkSimSuccessBg,
  simSuccessFg = DarkSimSuccessFg,
)

val LocalPyLineColors = staticCompositionLocalOf { LightSemanticColors }

private val LightColorScheme = lightColorScheme(
  primary = LightPrimary,
  onPrimary = LightOnPrimary,
  primaryContainer = LightPrimaryContainer,
  onPrimaryContainer = LightOnPrimaryContainer,
  secondary = LightSecondary,
  onSecondary = LightOnSecondary,
  secondaryContainer = LightSecondaryContainer,
  onSecondaryContainer = LightOnSecondaryContainer,
  tertiary = LightTertiary,
  onTertiary = LightOnTertiary,
  tertiaryContainer = LightTertiaryContainer,
  onTertiaryContainer = LightOnTertiaryContainer,
  background = LightBackground,
  onBackground = LightOnBackground,
  surface = LightSurface,
  onSurface = LightOnSurface,
  surfaceVariant = LightSurfaceVariant,
  onSurfaceVariant = LightOnSurfaceVariant,
  surfaceContainerLow = LightSurfaceContainerLow,
  surfaceContainerHigh = LightSurfaceContainerHigh,
  outline = LightOutline,
  outlineVariant = LightOutlineVariant,
  error = LightError,
  onError = LightOnError,
  errorContainer = LightErrorContainer,
  onErrorContainer = LightOnErrorContainer,
)

private val DarkColorScheme = darkColorScheme(
  primary = DarkPrimary,
  onPrimary = DarkOnPrimary,
  primaryContainer = DarkPrimaryContainer,
  onPrimaryContainer = DarkOnPrimaryContainer,
  secondary = DarkSecondary,
  onSecondary = DarkOnSecondary,
  secondaryContainer = DarkSecondaryContainer,
  onSecondaryContainer = DarkOnSecondaryContainer,
  tertiary = DarkTertiary,
  onTertiary = DarkOnTertiary,
  tertiaryContainer = DarkTertiaryContainer,
  onTertiaryContainer = DarkOnTertiaryContainer,
  background = DarkBackground,
  onBackground = DarkOnBackground,
  surface = DarkSurface,
  onSurface = DarkOnSurface,
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = DarkOnSurfaceVariant,
  surfaceContainerLow = DarkSurfaceContainerLow,
  surfaceContainerHigh = DarkSurfaceContainerHigh,
  outline = DarkOutline,
  outlineVariant = DarkOutlineVariant,
  error = DarkError,
  onError = DarkOnError,
  errorContainer = DarkErrorContainer,
  onErrorContainer = DarkOnErrorContainer,
)

val AppShapes = Shapes(
  small = RoundedCornerShape(8.dp),
  medium = RoundedCornerShape(14.dp),
  large = RoundedCornerShape(20.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun PyLineExplorerTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

  CompositionLocalProvider(LocalPyLineColors provides semanticColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      shapes = AppShapes,
      content = content,
    )
  }
}

object PyLineTheme {
  val semanticColors: PyLineSemanticColors
    @Composable get() = LocalPyLineColors.current
}
