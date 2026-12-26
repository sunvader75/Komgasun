package com.sunvader.komgasun.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val EditorialShapes =
  Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(7.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(18.dp),
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = EditorialVermilion80,
    onPrimary = EditorialVermilion20,
    primaryContainer = EditorialVermilion30,
    onPrimaryContainer = EditorialVermilion90,
    secondary = EditorialForest80,
    onSecondary = EditorialForest20,
    secondaryContainer = EditorialForest30,
    onSecondaryContainer = EditorialForest90,
    tertiary = EditorialOchre80,
    onTertiary = EditorialOchre20,
    tertiaryContainer = EditorialOchre30,
    onTertiaryContainer = EditorialOchre90,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = EditorialVermilion40,
    onPrimary = Color.White,
    primaryContainer = EditorialVermilion90,
    onPrimaryContainer = EditorialVermilion10,
    secondary = EditorialForest40,
    onSecondary = Color.White,
    secondaryContainer = EditorialForest90,
    onSecondaryContainer = EditorialForest10,
    tertiary = EditorialOchre40,
    onTertiary = Color.White,
    tertiaryContainer = EditorialOchre90,
    onTertiaryContainer = EditorialOchre10,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
  )

/**
 * Aplica al contenido la paleta editorial de la aplicación, sus formas y su tipografía Material.
 *
 * [darkTheme] sigue el modo del sistema por defecto. Si [dynamicColor] está activado,
 * usa los colores del dispositivo en Android 12 o posterior; en versiones anteriores
 * mantiene la paleta propia clara u oscura. Por defecto no usa colores dinámicos.
 * [content] se compone dentro de este tema, sin modificar el modo del sistema.
 */
@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Set to false to ensure a consistent, branded theme across phones and tablets
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    shapes = EditorialShapes,
    content = content,
  )
}
