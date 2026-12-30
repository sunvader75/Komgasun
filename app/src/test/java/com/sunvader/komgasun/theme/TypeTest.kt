package com.sunvader.komgasun.theme

import androidx.compose.ui.text.font.FontFamily
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class TypeTest {

    @Test
    fun typography_usesDefaultFontFamilyAcrossAllAppStyles() {
        val customizedStyles = listOf(
            "displaySmall" to Typography.displaySmall,
            "headlineMedium" to Typography.headlineMedium,
            "headlineSmall" to Typography.headlineSmall,
            "titleLarge" to Typography.titleLarge,
            "titleMedium" to Typography.titleMedium,
            "titleSmall" to Typography.titleSmall,
            "bodyLarge" to Typography.bodyLarge,
            "bodyMedium" to Typography.bodyMedium,
            "bodySmall" to Typography.bodySmall,
            "labelLarge" to Typography.labelLarge,
            "labelMedium" to Typography.labelMedium,
            "labelSmall" to Typography.labelSmall,
        )

        customizedStyles.forEach { (name, style) ->
            assertEquals("$name should use FontFamily.Default", FontFamily.Default, style.fontFamily)
        }

        val allStyles = customizedStyles + listOf(
            "displayLarge" to Typography.displayLarge,
            "displayMedium" to Typography.displayMedium,
            "headlineLarge" to Typography.headlineLarge,
        )

        allStyles.forEach { (name, style) ->
            assertNotEquals("$name should not use FontFamily.Serif", FontFamily.Serif, style.fontFamily)
        }
    }
}
