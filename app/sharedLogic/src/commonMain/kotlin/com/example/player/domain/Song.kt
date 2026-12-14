package com.example.player.domain

data class Song (
    val id: Int,
    val ownerId: Int,
    val title: String,
    val artist: String,
    val duration: Int,
    val isExplicit: Boolean,
    val genreId: Int? = null,
    val like: Boolean? = null,
    val url: String,
    val lyricsId: Int? = null,
    val cover: Cover? = null,
)