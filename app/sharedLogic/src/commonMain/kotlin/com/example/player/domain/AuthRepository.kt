package com.example.player.domain

import dev.lcdii.kmp_vk_music_api.core.DataError
import dev.lcdii.kmp_vk_music_api.core.EmptyResult

interface AuthRepository {
    suspend fun hasSession(): Boolean
    suspend fun login(login: String, password: String): EmptyResult<DataError>
    suspend fun logout()
}
