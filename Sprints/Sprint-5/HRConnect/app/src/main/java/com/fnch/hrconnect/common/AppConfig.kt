package com.fnch.hrconnect.common

/**
 * Описание назначения класса: Конфигурация приложения и константы сетевого взаимодействия.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
object AppConfig {
    const val BASE_API_URL: String = "https://api.hrconnect.local"
    const val TERMS_URL: String = "https://hrconnect.local/terms"
    const val PASSWORD_RECOVERY_URL: String = "https://hrconnect.local/forgot-password"
    const val DEFAULT_PAGE_SIZE: Int = 50
    const val MAX_FILE_SIZE_BYTES: Long = 10L * 1024L * 1024L
    val ALLOWED_FILE_EXTENSIONS: Set<String> = setOf("pdf", "doc", "docx", "txt", "png", "jpg", "jpeg")
}
