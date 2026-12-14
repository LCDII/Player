package com.example.player.domain.download

import dev.lcdii.kmp_vk_music_api.core.DataError

sealed interface DownloadError : DataError.Local {
    data object EmptyUrl : DownloadError
    data object BadPlaylist : DownloadError
    data object UnsupportedStream : DownloadError
    data object NoAudioStream : DownloadError
    data class FileSystem(val reason: String) : DownloadError
}
