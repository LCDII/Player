package com.example.player.data.auth

import com.example.player.domain.AuthRepository
import dev.lcdii.kmp_vk_music_api.core.DataError
import dev.lcdii.kmp_vk_music_api.core.EmptyResult
import dev.lcdii.kmp_vk_music_api.core.asEmptyDataResult
import dev.lcdii.kmp_vk_music_api.vk_api.JvmAuth
import dev.lcdii.kmp_vk_music_api.vk_api.VkApiSource

class JvmAuthRepository(
    private val auth: JvmAuth,
    private val api: VkApiSource,
) : AuthRepository {

    override suspend fun hasSession(): Boolean =
        api.isAuthorized()

    override suspend fun login(
        login: String,
        password: String,
    ): EmptyResult<DataError> =
        auth.auth(login, password).asEmptyDataResult()

    override suspend fun logout() {
        api.logout()
    }
}
