package com.sunvader.komgasun.data.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchFilterTest {

    @Test
    fun seriesMatchesSearch_blankQueryMatchesAll() {
        val series = SeriesDto(id = "s1", libraryId = "l1", name = "Batman")
        assertTrue(series.matchesSearch(""))
        assertTrue(series.matchesSearch("   "))
    }

    @Test
    fun seriesMatchesSearch_matchesTitlePublisherGenreAndTag() {
        val series = SeriesDto(
            id = "s1",
            libraryId = "l1",
            name = "batman-2016",
            metadata = SeriesMetadataDto(
                title = "Batman Rebirth",
                summary = "The Dark Knight returns",
                publisher = "DC Comics",
                genres = listOf("Superhero", "Noir"),
                tags = listOf("gotham", "detective")
            )
        )

        assertTrue(series.matchesSearch("rebirth"))
        assertTrue(series.matchesSearch("DC"))
        assertTrue(series.matchesSearch("noir"))
        assertTrue(series.matchesSearch("gotham"))
        assertTrue(series.matchesSearch("dark knight"))
        assertFalse(series.matchesSearch("spider-man"))
    }

    @Test
    fun bookMatchesSearch_matchesTitleSeriesAuthorAndTag() {
        val book = BookDto(
            id = "b1",
            seriesId = "s1",
            seriesTitle = "Sandman",
            name = "Preludes & Nocturnes.cbz",
            metadata = BookMetadataDto(
                title = "Sleep of the Just",
                number = "1",
                summary = "Morpheus is captured",
                authors = listOf(AuthorDto(name = "Neil Gaiman", role = "writer")),
                tags = listOf("vertigo", "fantasy")
            )
        )

        assertTrue(book.matchesSearch("sleep"))
        assertTrue(book.matchesSearch("sandman"))
        assertTrue(book.matchesSearch("gaiman"))
        assertTrue(book.matchesSearch("vertigo"))
        assertTrue(book.matchesSearch("morpheus"))
        assertFalse(book.matchesSearch("moore"))
    }
}
