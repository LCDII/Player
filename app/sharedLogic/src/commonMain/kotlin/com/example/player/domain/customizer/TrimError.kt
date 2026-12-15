package com.example.player.domain.customizer

import dev.lcdii.kmp_vk_music_api.core.DataError

sealed interface TrimError : DataError.Local {
    data object FfmpegNotFound : TrimError
    data object InvalidInterval : TrimError
    data class FileSystem(val reason: String) : TrimError
    data class Encoding(val reason: String) : TrimError
}