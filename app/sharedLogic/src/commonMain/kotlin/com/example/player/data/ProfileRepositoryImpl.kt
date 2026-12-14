package com.example.player.data

import com.example.player.domain.ProfileRepository
import com.example.player.domain.UserProfile
import dev.lcdii.kmp_vk_music_api.core.DataError
import dev.lcdii.kmp_vk_music_api.core.Result
import dev.lcdii.kmp_vk_music_api.core.map
import dev.lcdii.kmp_vk_music_api.vk_api.VkApiSource

class ProfileRepositoryImpl(
    private val api: VkApiSource,
) : ProfileRepository {

    override suspend fun getProfile(): Result<UserProfile, DataError.Remote> =
        api.getProfileInfo().map { it.toUserProfile() }

    override suspend fun getUserId(): Result<Int, DataError.Remote> =
        api.getUserId()
}
