package com.fnch.netlib.core

import android.util.Log

/**
 * Описание назначения класса: Логгер сетевой библиотеки NetLib с форматом сообщений [Тег_компонента]: Событие — Детали.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
object NetLogger {
    private const val TAG = "FNCH_NetLib"

    fun debug(component: String, event: String, details: String) {
        log("DEBUG", "[$component]: $event — $details", null)
    }

    fun info(component: String, event: String, details: String) {
        log("INFO", "[$component]: $event — $details", null)
    }

    fun error(component: String, event: String, details: String, throwable: Throwable? = null) {
        log("ERROR", "[$component]: $event — $details", throwable)
    }

    private fun log(level: String, msg: String, throwable: Throwable?) {
        try {
            when (level) {
                "DEBUG" -> Log.d(TAG, msg)
                "INFO" -> Log.i(TAG, msg)
                else -> Log.e(TAG, msg, throwable)
            }
        } catch (_: RuntimeException) {
            println("[$level] $msg")
        }
    }
}
