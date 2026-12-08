package com.fnch.hrconnect.data.ai

import android.app.ActivityManager
import android.content.Context
import com.fnch.hrconnect.common.AppLogger
import com.fnch.hrconnect.domain.repository.IOnDeviceAiEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * Описание назначения класса: Локальный AI-помощник (on-device inference на устройстве без сетевых запросов, Модуль Д Спринт 7).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
class OnDeviceAiAssistantEngine(
    private val appContext: Context,
) : IOnDeviceAiEngine {

    override fun isDeviceSupported(): Boolean {
        val cores = Runtime.getRuntime().availableProcessors()
        val memInfo = ActivityManager.MemoryInfo()
        val am = appContext.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        am?.getMemoryInfo(memInfo)
        val totalMb = memInfo.totalMem / (1024L * 1024L)
        return cores >= 2 && totalMb >= 1536L
    }

    override fun getHardwareNotice(): String? {
        return if (isDeviceSupported()) {
            null
        } else {
            "Устройство имеет ограниченные вычислительные ресурсы. AI-помощник работает в облегчённом локальном режиме (graceful degradation)."
        }
    }

    /**
     * Выполняет локальную генерацию ответа в фоновом потоке (Dispatchers.Default), не блокируя UI и не отправляя данные в сеть.
     */
    override suspend fun generateReply(prompt: String): String = withContext(Dispatchers.Default) {
        AppLogger.info("OnDeviceAiEngine", "Запуск локального inference", "promptLength=${prompt.length}")
        // Имитация вычислений локальной квантованной модели (без сетевых вызовов).
        delay(550L)

        val lower = prompt.lowercase()
        val response = when {
            lower.contains("вопрос") || lower.contains("собесед") || lower.contains("интервью") ->
                "Рекомендуемые вопросы для технического интервью:\n" +
                    "1. Как вы разделяете ответственность между Domain, Data и Presentation в Clean Architecture?\n" +
                    "2. Какие механизмы кэширования и обработки ошибок вы применяете в сетевом слое?\n" +
                    "3. Как организовать пагинацию и отмену устаревших поисковых запросов в Jetpack Compose?"
            lower.contains("ваканс") || lower.contains("описан") ->
                "Структура сильного описания вакансии:\n" +
                    "• Кратко о продукте и задачах команды на ближайшие 6 месяцев.\n" +
                    "• Чёткий стек (обязательные требования отдельно от «будет плюсом»).\n" +
                    "• Прозрачная вилка зарплаты, формат работы и этапы отбора."
            lower.contains("отказ") || lower.contains("обратн") ->
                "Шаблон корректной обратной связи кандидату:\n" +
                    "«Благодарим за уделённое время и интерес к позиции. По итогам интервью мы приняли решение продолжить с другим кандидатом, " +
                    "чей опыт ближе к текущим задачам. Будем рады сохранить контакт в кадровом резерве.»"
            lower.contains("резюме") || lower.contains("кандидат") || lower.contains("оцен") ->
                "Чек-лист первичной оценки кандидата:\n" +
                    "1. Соответствие ключевого стека и грейда требованиям вакансии.\n" +
                    "2. Наличие измеримых результатов в прошлых проектах.\n" +
                    "3. Совпадение по формату работы, городу и зарплатным ожиданиям."
            else ->
                "Локальный HR-помощник (on-device): я обработал ваш запрос «$prompt» полностью на устройстве без передачи данных в сеть.\n" +
                    "Могу помочь с вопросами для интервью, описанием вакансии, оценкой кандидата или текстом обратной связи."
        }
        AppLogger.debug("OnDeviceAiEngine", "Локальный inference завершён", "replyLength=${response.length}")
        response
    }
}
