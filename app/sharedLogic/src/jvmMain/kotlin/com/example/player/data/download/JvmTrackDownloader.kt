package com.example.player.data.download

import com.example.player.domain.Song
import com.example.player.domain.download.DownloadError
import com.example.player.domain.download.TrackDownloader
import dev.lcdii.kmp_vk_music_api.core.Result
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.nio.file.StandardCopyOption

class JvmTrackDownloader : TrackDownloader {

    override suspend fun download(
        song: Song,
        outputDir: String,
    ): Result<String, DownloadError> = withContext(Dispatchers.IO) {
        if (song.url.isBlank()) {
            return@withContext Result.Error(DownloadError.EmptyUrl)
        }

        val directory = try {
            Files.createDirectories(Paths.get(outputDir))
        } catch (e: Exception) {
            return@withContext Result.Error(
                DownloadError.FileSystem(e.message ?: "Cannot create output directory")
            )
        }

        val target = buildTarget(directory, song)
        val temp = try {
            Files.createTempFile(directory, ".vk-music-", ".m4a")
        } catch (e: Exception) {
            return@withContext Result.Error(
                DownloadError.FileSystem(e.message ?: "Cannot create temp file")
            )
        }

        try {
            val process = try {
                ProcessBuilder(
                    "ffmpeg",
                    "-hide_banner", "-loglevel", "error", "-nostdin", "-y",
                    "-i", song.url,
                    "-vn", "-acodec", "copy",
                    "-f", "ipod",
                    temp.toString(),
                ).redirectErrorStream(true).start()
            } catch (e: IOException) {
                return@withContext Result.Error(DownloadError.FfmpegNotFound)
            }

            val output = process.inputStream.bufferedReader().readText()
            val exitCode = process.waitFor()

            if (exitCode != 0) {
                val retryProcess = try {
                    ProcessBuilder(
                        "ffmpeg",
                        "-hide_banner", "-loglevel", "error", "-nostdin", "-y",
                        "-i", song.url,
                        "-vn", "-c:a", "aac", "-b:a", "256k",
                        "-f", "ipod",
                        temp.toString(),
                    ).redirectErrorStream(true).start()
                } catch (e: IOException) {
                    return@withContext Result.Error(DownloadError.FfmpegNotFound)
                }

                val retryOutput = retryProcess.inputStream.bufferedReader().readText()
                val retryExitCode = retryProcess.waitFor()

                if (retryExitCode != 0) {
                    val reason = retryOutput.trim().lines().lastOrNull().orEmpty()
                    return@withContext Result.Error(
                        DownloadError.Encoding(reason.ifBlank { "ffmpeg exited with code $retryExitCode" })
                    )
                }
            }

            try {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING)
            } catch (e: Exception) {
                return@withContext Result.Error(
                    DownloadError.FileSystem(e.message ?: "Cannot move file")
                )
            }

            Result.Success(target.toAbsolutePath().toString())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Error(DownloadError.Encoding(e.message ?: "Cannot download track"))
        } finally {
            runCatching { Files.deleteIfExists(temp) }
        }
    }

    private fun buildTarget(directory: Path, song: Song): Path {
        val baseName = "${song.artist} - ${song.title}"
            .replace(Regex("""[\\/:*?"<>|]"""), "_")
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(150)
            .ifBlank { "track" }

        var candidate = directory.resolve("$baseName.m4a")
        var index = 1

        while (Files.exists(candidate)) {
            candidate = directory.resolve("$baseName ($index).m4a")
            index++
        }

        return candidate
    }
}
