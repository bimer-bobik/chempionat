package com.fnch.hrconnect.domain.model

import android.graphics.Bitmap

/**
 * Описание назначения класса: Доменная модель соискателя для раздела «Соискатели. Главная» (Спринт 6).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
data class Applicant(
    val id: String,
    val fullName: String,
    val city: String,
    val desiredPosition: String,
    val status: String,
    val phone: String,
    val email: String = "",
    val avatarBitmap: Bitmap? = null,
)
