package com.example.player.domain.download

import com.example.player.domain.Song
import dev.lcdii.kmp_vk_music_api.core.DataError
import dev.lcdii.kmp_vk_music_api.core.Result

interface TrackDownloader {
    suspend fun download(song: Song, outputDir: String): Result<String, DataError>
}
