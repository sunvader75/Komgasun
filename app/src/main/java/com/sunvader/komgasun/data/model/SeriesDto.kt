package com.sunvader.komgasun.data.model

import kotlinx.serialization.Serializable

@Serializable
data class SeriesDto(
    val id: String,
    val libraryId: String,
    val name: String,
    val booksCount: Int = 0,
    val booksUnreadCount: Int = 0,
    val booksInProgressCount: Int = 0,
    val booksReadCount: Int = 0,
    val deleted: Boolean = false,
    val unavailable: Boolean = false,
    val metadata: SeriesMetadataDto = SeriesMetadataDto()
)

@Serializable
data class SeriesMetadataDto(
    val status: String = "",
    val title: String = "",
    val summary: String = "",
    val publisher: String = "",
    val genres: List<String> = emptyList(),
    val tags: List<String> = emptyList(),
    val totalBookCount: Int? = null
)
