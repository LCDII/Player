package com.example.player.data

import com.example.player.domain.Cover
import com.example.player.domain.Song
import dev.lcdii.kmp_vk_music_api.vk_api.data.dto.PhotoResponse
import dev.lcdii.kmp_vk_music_api.vk_api.data.dto.SongResponse

internal fun SongResponse.toSong(): Song = Song(
    id = id,
    ownerId = ownerId,
    title = title,
    artist = artist,
    duration = duration,
    isExplicit = isExplicit,
    genreId = genreId,
    like = like,
    url = url,
    lyricsId = lyricsId,
    cover = thumb?.toCover() ?: album?.thumb?.toCover(),
)

internal fun PhotoResponse.toCover(): Cover = Cover(
    width = width,
    height = height,
    id = id,
    photo34url = photo34url,
    photo68url = photo68url,
    photo135url = photo135url,
    photo270url = photo270url,
    photo300url = photo300url,
    photo600url = photo600url,
    photo1200url = photo1200url,
)
