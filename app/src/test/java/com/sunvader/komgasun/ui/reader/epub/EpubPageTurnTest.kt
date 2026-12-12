package com.sunvader.komgasun.ui.reader.epub

import org.junit.Assert.*
import org.junit.Test

class EpubPageTurnTest {
    @Test fun shortDragReturnsButDistanceOrForwardVelocityCompletes() {
        assertFalse(EpubPageTurn.complete(0.2f, 0f))
        assertTrue(EpubPageTurn.complete(0.34f, 0f))
        assertTrue(EpubPageTurn.complete(0.1f, 1.5f))
        assertFalse(EpubPageTurn.complete(0.1f, -2f))
    }

    @Test fun previewUsesAdjacentPageOrChapterWithoutChangingSource() {
        val source = EpubReaderUiState(currentChapterIndex = 1, page = 2, pageCount = 4)
        assertEquals(1.0, EpubPageTurn.destination(source, 3, 1)?.proportion)
        assertEquals(1.0 / 3, EpubPageTurn.destination(source, 3, -1)?.proportion)
        val next = EpubPageTurn.destination(source.copy(page = 3), 3, 1)!!
        assertEquals(2, next.currentChapterIndex)
        assertEquals(0.0, next.proportion, 0.0)
        val previous = EpubPageTurn.destination(source.copy(page = 0), 3, -1)!!
        assertEquals(0, previous.currentChapterIndex)
        assertEquals(1.0, previous.proportion, 0.0)
        assertEquals(2, source.page)
        assertNull(EpubPageTurn.destination(source.copy(currentChapterIndex = 0, page = 0), 3, -1))
        assertNull(EpubPageTurn.destination(source.copy(currentChapterIndex = 2, page = 3), 3, 1))
    }

    @Test fun existingTapZonesAndCenterControlsRemain() {
        assertEquals(-1, EpubPageTurn.tapDirection(0.1f))
        assertEquals(0, EpubPageTurn.tapDirection(0.5f))
        assertEquals(1, EpubPageTurn.tapDirection(0.9f))
    }

    @Test fun slideDistanceScalesWithViewportAndClampsToDpBounds() {
        assertEquals(0f, EpubPageTurn.slideDistance(0, 2f), 0f)
        assertEquals(0f, EpubPageTurn.slideDistance(-100, 2f), 0f)
        // Narrow phone viewport: 14% of 400 = 56 < 36dp * 2 = 72 -> clamped to 72
        assertEquals(72f, EpubPageTurn.slideDistance(400, 2f), 0.001f)
        // Mid viewport: 14% of 800 = 112 inside [72, 144]
        assertEquals(112f, EpubPageTurn.slideDistance(800, 2f), 0.001f)
        // Wide tablet viewport: 14% of 1600 = 224 > 72dp * 2 = 144 -> clamped to 144
        assertEquals(144f, EpubPageTurn.slideDistance(1600, 2f), 0.001f)
    }

    @Test fun dragOffsetFollowsDirectionWithSmoothEaseOutAndClamping() {
        assertEquals(0f, EpubPageTurn.dragOffset(0, 0.5f, 100f), 0f)
        assertEquals(0f, EpubPageTurn.dragOffset(1, 0f, 100f), 0f)
        assertEquals(0f, EpubPageTurn.dragOffset(1, -0.5f, 100f), 0f)
        // Forward (+1) moves left (negative); ease-out at 0.5 -> 1 - 0.25 = 0.75
        assertEquals(-75f, EpubPageTurn.dragOffset(1, 0.5f, 100f), 0.001f)
        assertEquals(-100f, EpubPageTurn.dragOffset(1, 1f, 100f), 0.001f)
        assertEquals(-100f, EpubPageTurn.dragOffset(1, 1.5f, 100f), 0.001f)
        // Backward (-1) moves right (positive)
        assertEquals(75f, EpubPageTurn.dragOffset(-1, 0.5f, 100f), 0.001f)
        assertEquals(100f, EpubPageTurn.dragOffset(-1, 1f, 100f), 0.001f)
    }

    @Test fun exitAndEnterOffsetsMatchDirectionAndStayZeroWhenNeutral() {
        assertEquals(-80f, EpubPageTurn.exitOffset(1, 80f), 0f)
        assertEquals(80f, EpubPageTurn.enterOffset(1, 80f), 0f)
        assertEquals(80f, EpubPageTurn.exitOffset(-1, 80f), 0f)
        assertEquals(-80f, EpubPageTurn.enterOffset(-1, 80f), 0f)
        assertEquals(0f, EpubPageTurn.exitOffset(0, 80f), 0f)
        assertEquals(0f, EpubPageTurn.enterOffset(0, 80f), 0f)
    }
}
