package com.example.player.data

import com.example.player.domain.UserProfile
import dev.lcdii.kmp_vk_music_api.vk_api.data.dto.VkApiResponse

internal fun VkApiResponse.ProfileInfo.toUserProfile(): UserProfile = UserProfile(
    id = id,
    firstName = firstName,
    lastName = lastName,
    screenName = screenName,
    photoUrl = photo200,
    city = city?.title,
    isVerified = isVerified,
)
