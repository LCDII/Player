package com.example.player.data

import com.example.player.domain.MusicRepository
import com.example.player.domain.Playlist
import com.example.player.domain.Song
import dev.lcdii.kmp_vk_music_api.core.DataError
import dev.lcdii.kmp_vk_music_api.core.Result
import dev.lcdii.kmp_vk_music_api.core.map
import dev.lcdii.kmp_vk_music_api.vk_api.VkApiSource
import dev.lcdii.kmp_vk_music_api.vk_api.domain.PlaylistAttributes

private const val POPULAR_PLAYLISTS_QUERY = "популярное"

class MusicRepositoryImpl(
    private val api: VkApiSource,
) : MusicRepository {

    override suspend fun getPopularSongs(count: Int): Result<List<Song>, DataError.Remote> =
        api.getPopular(count = count).map { response ->
            response.items.map { it.toSong() }
        }

    override suspend fun searchSongs(
        query: String,
        count: Int,
        offset: Int,
    ): Result<List<Song>, DataError.Remote> =
        api.searchAudio(query = query, count = count, offset = offset).map { response ->
            response.items.map { it.toSong() }
        }

    override suspend fun getUserSongs(
        userId: Int,
        count: Int,
        offset: Int,
    ): Result<List<Song>, DataError.Remote> =
        api.getUsersAudio(
            userId = userId,
            count = count,
            offset = offset,
        ).map { response ->
            response.items.map { it.toSong() }
        }

    override suspend fun getUserPlaylists(
        userId: Int,
        count: Int,
        offset: Int,
    ): Result<List<Playlist>, DataError.Remote> =
        api.getUsersPlaylists(
            userId = userId,
            count = count,
            offset = offset,
        ).map { response ->
            response.items.map { it.toPlaylist() }
        }

    override suspend fun getPopularPlaylists(count: Int): Result<List<Playlist>, DataError.Remote> =
        api.searchPlaylists(
            query = POPULAR_PLAYLISTS_QUERY,
            count = count,
        ).map { response ->
            response.items.map { it.toPlaylist() }
        }

    override suspend fun getPlaylistSongs(
        ownerId: Int,
        playlistId: Int,
        accessKey: String,
        count: Int,
        offset: Int,
    ): Result<List<Song>, DataError.Remote> =
        api.getUsersAudio(
            userId = ownerId,
            count = count,
            offset = offset,
            playlistAttributes = PlaylistAttributes(
                playlistId = playlistId,
                accessKey = accessKey,
            ),
        ).map { response ->
            response.items.map { it.toSong() }
        }

    override suspend fun refreshSongUrl(song: Song): Result<Song, DataError.Remote> =
        api.getAudioById(
            audioIds = listOf("${song.ownerId}_${song.id}"),
        ).map { response ->
            response.items.firstOrNull()?.toSong() ?: song
        }
}
