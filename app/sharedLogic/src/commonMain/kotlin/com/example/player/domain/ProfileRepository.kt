package com.example.player.domain

import dev.lcdii.kmp_vk_music_api.core.DataError
import dev.lcdii.kmp_vk_music_api.core.Result

interface ProfileRepository {
    suspend fun getProfile(): Result<UserProfile, DataError.Remote>
    suspend fun getUserId(): Result<Int, DataError.Remote>
}
