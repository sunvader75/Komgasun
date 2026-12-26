package com.sunvader.komgasun.data.model

/**
 * Modo de apariencia de la aplicación.
 * [LIGHT] y [DARK] fijan el tema independientemente del ajuste del sistema;
 * [SYSTEM] sigue el modo claro u oscuro del dispositivo.
 */
enum class ThemeMode(val label: String) {
    LIGHT("Modo claro"),
    DARK("Modo oscuro"),
    SYSTEM("Del dispositivo");

    fun resolveDarkTheme(isSystemDark: Boolean): Boolean = when (this) {
        LIGHT -> false
        DARK -> true
        SYSTEM -> isSystemDark
    }

    companion object {
        fun fromStoredValue(value: String?): ThemeMode =
            entries.firstOrNull { it.name == value } ?: SYSTEM
    }
}
