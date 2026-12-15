package com.example.player

import com.example.player.data.download.JvmTrackDownloader
import com.example.player.data.download.JvmTrackTrimmer
import com.example.player.domain.Song
import dev.lcdii.kmp_vk_music_api.core.Result
import kotlinx.coroutines.runBlocking

fun main() {
    // Вставь сюда ссылку на index.m3u8
    val url = "https://vd642.okcdn.ru/expires/1797597421650/clientType/58/srcIp/176.213.4.136/type/2/mid/15262834650878/id/17519634615038/ms/178.237.23.127/srcAg/VK_ANDROID/urls/185.180.203.39/pr/110/ct/28/sig/Y6F-l7TEUI8/ondemand/CP6V5Nzx_QMaFAj-leTc8f0DEP6V9Nzx_QMYbiABKAIwA994wEDixzQW/fn/track.m3u8"

    // Длительность трека в секундах (границы обрезки ограничены 0..duration)
    val durationSeconds = 142
    // Интервал обрезки в секундах: откуда и докуда
    val fromSeconds = 30
    val toSeconds = 60

    val song = Song(
        id = 0,
        ownerId = 0,
        title = "track",
        artist = "artist",
        duration = durationSeconds,
        isExplicit = false,
        url = url,
    )

    val outputDir = "downloads"

    runBlocking {
        when (val downloaded = JvmTrackDownloader().download(song, outputDir)) {
            is Result.Error -> println("Ошибка загрузки: ${downloaded.error}")
            is Result.Success -> {
                println("Сохранено: ${downloaded.data}")

                when (
                    val trimmed = JvmTrackTrimmer().trim(
                        song = song,
                        inputPath = downloaded.data,
                        outputDir = outputDir,
                        startSeconds = fromSeconds,
                        endSeconds = toSeconds,
                    )
                ) {
                    is Result.Error -> println("Ошибка обрезки: ${trimmed.error}")
                    is Result.Success -> println("Обрезано: ${trimmed.data}")
                }
            }
        }
    }
}
