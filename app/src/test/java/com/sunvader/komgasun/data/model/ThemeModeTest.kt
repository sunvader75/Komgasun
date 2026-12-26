package com.sunvader.komgasun.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeModeTest {

    @Test
    fun resolveDarkTheme_lightAlwaysFalse() {
        assertFalse(ThemeMode.LIGHT.resolveDarkTheme(isSystemDark = true))
        assertFalse(ThemeMode.LIGHT.resolveDarkTheme(isSystemDark = false))
    }

    @Test
    fun resolveDarkTheme_darkAlwaysTrue() {
        assertTrue(ThemeMode.DARK.resolveDarkTheme(isSystemDark = true))
        assertTrue(ThemeMode.DARK.resolveDarkTheme(isSystemDark = false))
    }

    @Test
    fun resolveDarkTheme_systemFollowsDevice() {
        assertTrue(ThemeMode.SYSTEM.resolveDarkTheme(isSystemDark = true))
        assertFalse(ThemeMode.SYSTEM.resolveDarkTheme(isSystemDark = false))
    }

    @Test
    fun fromStoredValue_mapsValidValuesAndDefaultsToSystem() {
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromStoredValue("LIGHT"))
        assertEquals(ThemeMode.DARK, ThemeMode.fromStoredValue("DARK"))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStoredValue("SYSTEM"))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStoredValue(null))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStoredValue(""))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStoredValue("UNKNOWN"))
    }
}
