package com.fnch.uikit.common

import android.util.Log

/**
 * Описание назначения класса: Перечисление уровней логирования UIKit в соответствии со стандартом проекта.
 * Дата создания: 07-12-2026
 * Автор создания: Участник
 */
enum class HrLogLevel {
    DEBUG,
    INFO,
    ERROR,
}

/**
 * Описание назначения класса: Абстракция логгера для соблюдения принципа инверсии зависимостей (DIP).
 * Дата создания: 07-12-2026
 * Автор создания: Участник
 */
interface IHrLogger {
    /**
     * Записывает отладочное сообщение.
     *
     * @param componentTag Тег компонента.
     * @param event Наименование события.
     * @param details Детали события.
     */
    fun debug(componentTag: String, event: String, details: String)

    /**
     * Записывает информационное сообщение жизненного цикла или пользовательского действия.
     *
     * @param componentTag Тег компонента.
     * @param event Наименование события.
     * @param details Детали события.
     */
    fun info(componentTag: String, event: String, details: String)

    /**
     * Записывает сообщение об ошибке или исключении.
     *
     * @param componentTag Тег компонента.
     * @param event Наименование события.
     * @param details Детали ошибки.
     * @param throwable Опциональное исключение.
     */
    fun error(componentTag: String, event: String, details: String, throwable: Throwable? = null)
}

/**
 * Описание назначения класса: Единый логгер библиотеки UIKit, форматирующий сообщения в виде `[Тег_компонента]: Событие — Детали`.
 * Дата создания: 07-12-2026
 * Автор создания: Участник
 */
object HrLogger : IHrLogger {
    private const val LOG_TAG = "FNCH_UIKit"

    /**
     * Форматирует сообщение лога согласно единому стандарту.
     *
     * @param componentTag Имя класса или компонента.
     * @param event Событие.
     * @param details Подробности события.
     * @return Отформатированная строка лога.
     */
    fun formatMessage(componentTag: String, event: String, details: String): String =
        "[$componentTag]: $event — $details"

    override fun debug(componentTag: String, event: String, details: String) {
        emit(HrLogLevel.DEBUG, formatMessage(componentTag, event, details), null)
    }

    override fun info(componentTag: String, event: String, details: String) {
        emit(HrLogLevel.INFO, formatMessage(componentTag, event, details), null)
    }

    override fun error(componentTag: String, event: String, details: String, throwable: Throwable?) {
        emit(HrLogLevel.ERROR, formatMessage(componentTag, event, details), throwable)
    }

    private fun emit(level: HrLogLevel, message: String, throwable: Throwable?) {
        // Безопасная отправка в android.util.Log с fallback на stdout при запуске локальных JVM unit-тестов.
        try {
            when (level) {
                HrLogLevel.DEBUG -> Log.d(LOG_TAG, message)
                HrLogLevel.INFO -> Log.i(LOG_TAG, message)
                HrLogLevel.ERROR -> Log.e(LOG_TAG, message, throwable)
            }
        } catch (_: RuntimeException) {
            println("[$level] $message")
            throwable?.printStackTrace()
        }
    }
}
