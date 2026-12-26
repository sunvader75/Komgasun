package com.sunvader.komgasun.ui.common

/**
 * Clasificación adaptativa de diseño para alternar entre experiencia móvil
 * de una mano (COMPACT) y distribución maestro-detalle de tablet (EXPANDED).
 */
enum class EditorialLayoutMode {
  COMPACT,
  EXPANDED;

  companion object {
    const val EXPANDED_BREAKPOINT_DP: Int = 840

    fun fromWidthDp(widthDp: Int): EditorialLayoutMode =
      if (widthDp >= EXPANDED_BREAKPOINT_DP) EXPANDED else COMPACT
  }
}

/**
 * Número de columnas recomendadas para la tira «Continuar leyendo» según el ancho disponible.
 */
fun editorialDeskColumns(availableWidthDp: Int): Int =
  when {
    availableWidthDp >= 900 -> 3
    availableWidthDp >= 600 -> 2
    else -> 1
  }

/**
 * Número de columnas recomendadas para las tarjetas de bibliotecas según el ancho disponible.
 */
fun editorialLibraryColumns(availableWidthDp: Int): Int =
  if (availableWidthDp >= 600) 2 else 1
