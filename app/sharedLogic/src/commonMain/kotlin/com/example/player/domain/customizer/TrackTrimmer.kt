package com.example.player.domain.customizer

import com.example.player.domain.Song
import dev.lcdii.kmp_vk_music_api.core.Result

interface TrackTrimmer {
    suspend fun trim(
        song: Song,
        inputPath: String,
        outputDir: String,
        startSeconds: Int,
        endSeconds: Int,
    ): Result<String, TrimError>
}