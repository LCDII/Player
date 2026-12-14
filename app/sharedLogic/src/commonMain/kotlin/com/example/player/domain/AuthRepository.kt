package com.example.player.domain

import dev.lcdii.kmp_vk_music_api.core.DataError
import dev.lcdii.kmp_vk_music_api.core.Result

interface AuthRepository {
    suspend fun hasSession(): Boolean
    suspend fun login(login: String, password: String): Result<Unit, DataError>
    suspend fun logout()
}
