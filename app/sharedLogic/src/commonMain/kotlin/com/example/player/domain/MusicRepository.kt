package com.example.player.domain

import dev.lcdii.kmp_vk_music_api.core.DataError
import dev.lcdii.kmp_vk_music_api.core.Result

interface MusicRepository {
    suspend fun getPopularSongs(count: Int = 50): Result<List<Song>, DataError.Remote>

    suspend fun searchSongs(
        query: String,
        count: Int = 50,
        offset: Int = 0,
    ): Result<List<Song>, DataError.Remote>

    suspend fun getUserSongs(
        userId: Int,
        count: Int = 100,
        offset: Int = 0,
    ): Result<List<Song>, DataError.Remote>

    suspend fun getUserPlaylists(
        userId: Int,
        count: Int = 100,
        offset: Int = 0,
    ): Result<List<Playlist>, DataError.Remote>

    suspend fun getPopularPlaylists(count: Int = 20): Result<List<Playlist>, DataError.Remote>

    suspend fun getPlaylistSongs(
        ownerId: Int,
        playlistId: Int,
        accessKey: String,
        count: Int = 100,
        offset: Int = 0,
    ): Result<List<Song>, DataError.Remote>

    suspend fun refreshSongUrl(song: Song): Result<Song, DataError.Remote>
}
