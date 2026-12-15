package com.example.player.domain.download

import dev.lcdii.kmp_vk_music_api.core.DataError

sealed interface DownloadError : DataError.Local {
    data object EmptyUrl : DownloadError
    data object FfmpegNotFound : DownloadError
    data class FileSystem(val reason: String) : DownloadError
    data class Encoding(val reason: String) : DownloadError
}
