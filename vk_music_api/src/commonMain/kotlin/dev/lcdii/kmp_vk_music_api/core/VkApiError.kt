package dev.lcdii.kmp_vk_music_api.core

public sealed interface VkApiError : Error {

    public data class CodeError(
        val code: Int,
        val message: String,
        //TODO request params
    ) : VkApiError

    public sealed interface Auth : VkApiError {

        public data class Captcha(
            val redirectUri: String,
        ) : Auth

        public data class Validation(
            val validationType: String?,
            val sid: String,
            val description: String?,
        ) : Auth

        public data class InvalidValidationCode(
            val description: String?,
        ) : Auth

        public data class InvalidClient(
            val description: String?,
        ) : Auth

        public data class InvalidToken(
            val description: String?,
        ) : Auth

        public data class Unknown(
            val description: String?,
        ) : Auth
    }

    public data class UnknownError(
        val json: String,
    ) : VkApiError
}
