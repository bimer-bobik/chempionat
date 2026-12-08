package com.fnch.hrconnect.common

import android.util.Log

/**
 * Описание назначения класса: Единый логгер приложения в формате «[Тег_компонента]: Событие — Детали».
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
object AppLogger {

    private const val LOG_TAG = "HRConnect"

    /**
     * Записывает отладочное событие (DEBUG).
     */
    fun debug(component: String, event: String, details: String = "") {
        emit("DEBUG", formatMessage(component, event, details)) { msg -> Log.d(LOG_TAG, msg) }
    }

    /**
     * Записывает информационное событие (INFO).
     */
    fun info(component: String, event: String, details: String = "") {
        emit("INFO", formatMessage(component, event, details)) { msg -> Log.i(LOG_TAG, msg) }
    }

    /**
     * Записывает ошибку (ERROR) с опциональным исключением.
     */
    fun error(component: String, event: String, details: String = "", throwable: Throwable? = null) {
        emit("ERROR", formatMessage(component, event, details)) { msg -> Log.e(LOG_TAG, msg, throwable) }
    }

    private fun formatMessage(component: String, event: String, details: String): String {
        return if (details.isBlank()) "[$component]: $event" else "[$component]: $event — $details"
    }

    private fun emit(level: String, formatted: String, androidCall: (String) -> Int) {
        try {
            androidCall(formatted)
        } catch (_: RuntimeException) {
            println("$level $formatted")
        }
    }
}
