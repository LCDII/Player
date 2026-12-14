package com.example.player.data

import com.example.player.domain.Artist
import com.example.player.domain.Genre
import com.example.player.domain.Playlist
import dev.lcdii.kmp_vk_music_api.vk_api.data.dto.AlbumResponse
import dev.lcdii.kmp_vk_music_api.vk_api.data.dto.GenreResponse
import dev.lcdii.kmp_vk_music_api.vk_api.data.dto.SongArtistResponse

internal fun AlbumResponse.toPlaylist(): Playlist = Playlist(
    id = id,
    ownerId = ownerId,
    type = type,
    title = title,
    description = description,
    count = count,
    followers = followers,
    plays = plays,
    genres = genres.map(GenreResponse::toGenre),
    isFollowing = isFollowing,
    cover = photo?.toCover(),
    accessKey = accessKey,
    isExplicit = isExplicit,
    year = year,
    mainArtists = mainArtists?.map(SongArtistResponse::toArtist),
)

internal fun GenreResponse.toGenre(): Genre = Genre(
    id = id,
    name = name,
)

internal fun SongArtistResponse.toArtist(): Artist = Artist(
    name = name,
    domain = domain,
    id = id,
)
