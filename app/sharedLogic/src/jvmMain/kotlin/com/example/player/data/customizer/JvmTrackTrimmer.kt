package com.example.player.data.customizer

import com.example.player.domain.Song
import com.example.player.domain.customizer.TrackTrimmer
import com.example.player.domain.customizer.TrimError
import dev.lcdii.kmp_vk_music_api.core.Result
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.nio.file.StandardCopyOption

class JvmTrackTrimmer : TrackTrimmer {

    override suspend fun trim(
        song: Song,
        inputPath: String,
        outputDir: String,
        startSeconds: Int,
        endSeconds: Int,
    ): Result<String, TrimError> = withContext(Dispatchers.IO) {
        val duration = song.duration.coerceAtLeast(0)
        val start = startSeconds.coerceIn(0, duration)
        val end = endSeconds.coerceIn(0, duration)

        if (start >= end) {
            return@withContext Result.Error(TrimError.InvalidInterval)
        }

        val input = Paths.get(inputPath)
        if (!Files.isRegularFile(input)) {
            return@withContext Result.Error(TrimError.FileSystem("Input file not found"))
        }

        val directory = try {
            Files.createDirectories(Paths.get(outputDir))
        } catch (e: Exception) {
            return@withContext Result.Error(
                TrimError.FileSystem(e.message ?: "Cannot create output directory")
            )
        }

        val target = buildTarget(directory, song, start, end)
        val temp = try {
            Files.createTempFile(directory, ".vk-music-", ".m4a")
        } catch (e: Exception) {
            return@withContext Result.Error(
                TrimError.FileSystem(e.message ?: "Cannot create temp file")
            )
        }

        try {
            val process = try {
                ProcessBuilder(
                    "ffmpeg",
                    "-hide_banner", "-loglevel", "error", "-nostdin", "-y",
                    "-ss", start.toString(),
                    "-i", input.toString(),
                    "-t", (end - start).toString(),
                    "-vn", "-acodec", "copy",
                    "-f", "ipod",
                    temp.toString(),
                ).redirectErrorStream(true).start()
            } catch (e: IOException) {
                return@withContext Result.Error(TrimError.FfmpegNotFound)
            }

            val output = process.inputStream.bufferedReader().readText()
            val exitCode = process.waitFor()

            if (exitCode != 0) {
                val reason = output.trim().lines().lastOrNull().orEmpty()
                return@withContext Result.Error(
                    TrimError.Encoding(reason.ifBlank { "ffmpeg exited with code $exitCode" })
                )
            }

            try {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING)
            } catch (e: Exception) {
                return@withContext Result.Error(
                    TrimError.FileSystem(e.message ?: "Cannot move file")
                )
            }

            Result.Success(target.toAbsolutePath().toString())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Error(TrimError.Encoding(e.message ?: "Cannot trim track"))
        } finally {
            runCatching { Files.deleteIfExists(temp) }
        }
    }

    private fun buildTarget(directory: Path, song: Song, start: Int, end: Int): Path {
        val baseName = "${song.artist} - ${song.title} ($start-$end)"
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