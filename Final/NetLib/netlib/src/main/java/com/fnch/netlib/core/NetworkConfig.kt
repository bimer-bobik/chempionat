package com.fnch.netlib.core

/**
 * Описание назначения класса: Единая конфигурация сетевого слоя NetLib (базовый URL, таймауты, заголовки).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
data class NetworkConfig(
    val baseUrl: String,
    val connectTimeoutMs: Long = 15_000L,
    val readTimeoutMs: Long = 30_000L,
    val writeTimeoutMs: Long = 30_000L,
) {
    /** Возвращает нормализованный базовый URL без завершающего слэша. */
    fun normalizedBaseUrl(): String = baseUrl.trimEnd('/')
}
