package com.example.player.domain



data class Playlist(
    val id: Int,
    val ownerId: Int,
    val type: Int,
    val title: String,
    val description: String,
    val count: Int,
    val followers: Int,
    val plays: Int,
    val genres: List<Genre> = emptyList(),
    val isFollowing: Boolean,
    val cover: Cover? = null,
    //val permissions: PermissionsResponse,
    //val playButton: Boolean,
    val accessKey: String,
    //val albumType: String,
    val isExplicit: Boolean? = null,
    //val mainColor: String? = null,
    val year: Int? = null,
    val mainArtists: List<Artist>? = null
)