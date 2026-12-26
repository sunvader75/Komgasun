package com.sunvader.komgasun.ui.common

import org.junit.Assert.assertEquals
import org.junit.Test

class EditorialLayoutTest {

  @Test
  fun classifiesCompactWidthBelow840Dp() {
    assertEquals(EditorialLayoutMode.COMPACT, EditorialLayoutMode.fromWidthDp(360))
    assertEquals(EditorialLayoutMode.COMPACT, EditorialLayoutMode.fromWidthDp(390))
    assertEquals(EditorialLayoutMode.COMPACT, EditorialLayoutMode.fromWidthDp(839))
  }

  @Test
  fun classifiesExpandedWidthAtOrAbove840Dp() {
    assertEquals(EditorialLayoutMode.EXPANDED, EditorialLayoutMode.fromWidthDp(840))
    assertEquals(EditorialLayoutMode.EXPANDED, EditorialLayoutMode.fromWidthDp(1024))
    assertEquals(EditorialLayoutMode.EXPANDED, EditorialLayoutMode.fromWidthDp(1280))
  }

  @Test
  fun calculatesContinueReadingDeskColumnsForAvailableWidth() {
    assertEquals(1, editorialDeskColumns(390))
    assertEquals(2, editorialDeskColumns(680))
    assertEquals(3, editorialDeskColumns(960))
  }

  @Test
  fun calculatesLibraryCardColumnsForAvailableWidth() {
    assertEquals(1, editorialLibraryColumns(390))
    assertEquals(2, editorialLibraryColumns(700))
    assertEquals(2, editorialLibraryColumns(1000))
  }
}
