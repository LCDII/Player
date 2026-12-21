package com.example.player

import com.example.player.di.jvmSharedModule
import com.example.player.di.sharedModule
import com.example.player.domain.AuthRepository
import com.example.player.domain.MusicRepository
import com.example.player.domain.Playlist
import com.example.player.domain.ProfileRepository
import com.example.player.domain.Song
import com.example.player.domain.customizer.TrackTrimmer
import com.example.player.domain.download.TrackDownloader
import dev.lcdii.kmp_vk_music_api.core.DataError
import dev.lcdii.kmp_vk_music_api.core.Result
import dev.lcdii.kmp_vk_music_api.di.VkApiKoinModules
import kotlinx.coroutines.runBlocking
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import kotlin.system.exitProcess

fun main() {
    runBlocking {
        val koin = startKoin {
            modules(VkApiKoinModules.modules + sharedModule + jvmSharedModule)
        }.koin

        val musicRepository = koin.get<MusicRepository>()
        val profileRepository = koin.get<ProfileRepository>()
        val authRepository = koin.get<AuthRepository>()
        val downloader = koin.get<TrackDownloader>()
        val trimmer = koin.get<TrackTrimmer>()

        val outputDir = "downloads"
        var lastSongs = emptyList<Song>()
        var lastPlaylists = emptyList<Playlist>()
        var lastDownloadedSong: Song? = null
        var lastDownloadedPath: String? = null

        println(if (authRepository.hasSession()) "Сессия: есть" else "Сессия: нет")

        while (true) {
            println()
            println(
                """
                1 — войти
                2 — выйти из аккаунта
                3 — популярные треки
                4 — поиск треков
                5 — мои треки
                6 — популярные плейлисты
                7 — мои плейлисты
                8 — треки плейлиста из последнего списка
                9 — скачать трек из последнего списка
                10 — обрезать последний скачанный трек
                0 — выход
                """.trimIndent()
            )

            when (readText("Выберите пункт: ")) {
                "1" -> {
                    val login = readText("Логин: ") ?: continue
                    val password = readText("Пароль: ") ?: continue

                    when (val result = authRepository.login(login, password)) {
                        is Result.Success -> println("Вход выполнен")
                        is Result.Error -> println("Ошибка: ${result.error}")
                    }
                }

                "2" -> {
                    authRepository.logout()
                    println("Вы вышли из аккаунта")
                }

                "3" -> {
                    val songs = printSongResult(musicRepository.getPopularSongs())
                    if (songs != null) lastSongs = songs
                }

                "4" -> {
                    val query = readText("Что искать: ") ?: continue
                    if (query.isBlank()) {
                        println("Пустой запрос")
                        continue
                    }

                    val songs = printSongResult(musicRepository.searchSongs(query))
                    if (songs != null) lastSongs = songs
                }

                "5" -> {
                    when (val userIdResult = profileRepository.getUserId()) {
                        is Result.Error -> println("Ошибка: ${userIdResult.error}")
                        is Result.Success -> {
                            val songs = printSongResult(musicRepository.getUserSongs(userIdResult.data))
                            if (songs != null) lastSongs = songs
                        }
                    }
                }

                "6" -> {
                    val playlists = printPlaylistResult(musicRepository.getPopularPlaylists())
                    if (playlists != null) lastPlaylists = playlists
                }

                "7" -> {
                    when (val userIdResult = profileRepository.getUserId()) {
                        is Result.Error -> println("Ошибка: ${userIdResult.error}")
                        is Result.Success -> {
                            val playlists = printPlaylistResult(musicRepository.getUserPlaylists(userIdResult.data))
                            if (playlists != null) lastPlaylists = playlists
                        }
                    }
                }

                "8" -> {
                    if (lastPlaylists.isEmpty()) {
                        println("Сначала загрузи плейлисты (пункт 6 или 7)")
                        continue
                    }

                    printPlaylists(lastPlaylists)
                    val index = readInt("Номер плейлиста: ") ?: continue
                    val playlist = lastPlaylists.getOrNull(index - 1)
                    if (playlist == null) {
                        println("Нет такого плейлиста")
                        continue
                    }

                    val songs = printSongResult(
                        musicRepository.getPlaylistSongs(
                            ownerId = playlist.ownerId,
                            playlistId = playlist.id,
                            accessKey = playlist.accessKey,
                        )
                    )
                    if (songs != null) lastSongs = songs
                }

                "9" -> {
                    if (lastSongs.isEmpty()) {
                        println("Сначала получи список треков (пункты 3, 4, 5 или 8)")
                        continue
                    }

                    printSongs(lastSongs)
                    val index = readInt("Номер трека: ") ?: continue
                    val song = lastSongs.getOrNull(index - 1)
                    if (song == null) {
                        println("Нет такого трека")
                        continue
                    }

                    when (val result = downloader.download(song, outputDir)) {
                        is Result.Success -> {
                            lastDownloadedSong = song
                            lastDownloadedPath = result.data
                            println("Сохранено: ${result.data}")
                        }
                        is Result.Error -> println("Ошибка: ${result.error}")
                    }
                }

                "10" -> {
                    val song = lastDownloadedSong
                    val path = lastDownloadedPath
                    if (song == null || path == null) {
                        println("Сначала скачай трек (пункт 9)")
                        continue
                    }

                    println("Трек: ${song.artist} — ${song.title}, длительность ${song.duration} сек")
                    val start = readInt("Откуда, сек: ") ?: continue
                    val end = readInt("Докуда, сек: ") ?: continue

                    when (val result = trimmer.trim(song, path, outputDir, start, end)) {
                        is Result.Success -> println("Обрезано: ${result.data}")
                        is Result.Error -> println("Ошибка: ${result.error}")
                    }
                }

                "0", null -> return@runBlocking

                else -> println("Нет такого пункта")
            }
        }
    }

    stopKoin()
    exitProcess(0)
}

private fun readText(prompt: String): String? {
    print(prompt)
    return readlnOrNull()?.trim()
}

private fun readInt(prompt: String): Int? {
    while (true) {
        val text = readText(prompt) ?: return null
        val value = text.toIntOrNull()
        if (value != null) return value
        println("Введите число")
    }
}

private fun printSongResult(result: Result<List<Song>, DataError.Remote>): List<Song>? {
    return when (result) {
        is Result.Success -> {
            printSongs(result.data)
            result.data
        }
        is Result.Error -> {
            println("Ошибка: ${result.error}")
            null
        }
    }
}

private fun printPlaylistResult(result: Result<List<Playlist>, DataError.Remote>): List<Playlist>? {
    return when (result) {
        is Result.Success -> {
            printPlaylists(result.data)
            result.data
        }
        is Result.Error -> {
            println("Ошибка: ${result.error}")
            null
        }
    }
}

private fun printSongs(songs: List<Song>) {
    if (songs.isEmpty()) {
        println("Треки не найдены")
        return
    }

    songs.forEachIndexed { index, song ->
        println("${index + 1}. ${song.artist} — ${song.title} (${song.duration} сек) - ${song.url}")
    }
}

private fun printPlaylists(playlists: List<Playlist>) {
    if (playlists.isEmpty()) {
        println("Плейлисты не найдены")
        return
    }

    playlists.forEachIndexed { index, playlist ->
        println("${index + 1}. ${playlist.title} (${playlist.count} треков)")
    }
}
