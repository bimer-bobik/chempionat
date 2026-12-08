package com.fnch.hrconnect.domain.validation

import com.fnch.hrconnect.common.AppConfig

/**
 * Описание назначения класса: Валидатор 3-шаговой формы создания/редактирования вакансии (проверка длины, типов данных и файлов).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
class VacancyFormValidator {

    companion object {
        const val MAX_TITLE_LENGTH = 120
        const val MAX_SALARY_LENGTH = 40
        const val MAX_TEXT_LENGTH = 2000
        private val DATE_REGEX = Regex("^(\\d{2}\\.\\d{2}\\.\\d{4}|\\d{4}-\\d{2}-\\d{2})$")
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        private val SALARY_REGEX = Regex("^[0-9\\s\\-–₽$€руб.отдоОТДО]+$")
    }

    /**
     * Проверяет название вакансии (обязательность и ограничение длины).
     */
    fun validateTitle(value: String): String? = when {
        value.trim().isEmpty() -> "Введите название вакансии"
        value.length > MAX_TITLE_LENGTH -> "Превышена максимальная длина ($MAX_TITLE_LENGTH символов)"
        else -> null
    }

    /**
     * Проверяет дату открытия (формат ДД.ММ.ГГГГ или ГГГГ-ММ-ДД).
     */
    fun validateOpenDate(value: String): String? = when {
        value.trim().isEmpty() -> "Укажите дату открытия"
        !DATE_REGEX.matches(value.trim()) -> "Некорректный формат даты (ожидается ДД.ММ.ГГГГ)"
        else -> null
    }

    /**
     * Проверяет должность.
     */
    fun validatePosition(value: String): String? =
        if (value.trim().isEmpty()) "Выберите должность" else null

    /**
     * Проверяет зарплату (обязательность, длину и допустимый тип данных).
     */
    fun validateSalary(value: String): String? = when {
        value.trim().isEmpty() -> "Укажите зарплату"
        value.length > MAX_SALARY_LENGTH -> "Превышена максимальная длина ($MAX_SALARY_LENGTH символов)"
        !SALARY_REGEX.matches(value.trim()) -> "Некорректный тип данных: используйте числа и диапазон"
        else -> null
    }

    /**
     * Проверяет требуемое количество кандидатов (целое положительное число).
     */
    fun validateRequiredCount(value: String): String? {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) return "Укажите требуемое количество"
        val number = trimmed.toIntOrNull() ?: return "Некорректный тип данных: введите целое число"
        return if (number <= 0) "Значение должно быть больше 0" else null
    }

    /**
     * Проверяет текстовые поля 2-го шага на обязательность и максимальную длину.
     */
    fun validateDescription(value: String): String? = when {
        value.trim().isEmpty() -> "Заполните описание и обязанности"
        value.length > MAX_TEXT_LENGTH -> "Превышена максимальная длина ($MAX_TEXT_LENGTH символов)"
        else -> null
    }

    /**
     * Проверяет опциональное текстовое поле на максимальную длину.
     */
    fun validateOptionalLongText(value: String): String? =
        if (value.length > MAX_TEXT_LENGTH) "Превышена максимальная длина ($MAX_TEXT_LENGTH символов)" else null

    /**
     * Проверяет формат и размер прикрепляемого файла.
     */
    fun validateFile(fileName: String, sizeBytes: Long): String? {
        val ext = fileName.substringAfterLast('.', "").lowercase()
        if (ext !in AppConfig.ALLOWED_FILE_EXTENSIONS) {
            return "Недопустимый формат файла (.$ext). Разрешены: ${AppConfig.ALLOWED_FILE_EXTENSIONS.joinToString(", ")}"
        }
        if (sizeBytes > AppConfig.MAX_FILE_SIZE_BYTES) {
            return "Размер файла превышает допустимый лимит 10 МБ"
        }
        return null
    }

    /**
     * Проверяет корректность email на шаге 3.
     */
    fun validateEmail(value: String): String? {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) return null
        return if (!EMAIL_REGEX.matches(trimmed)) "Некорректный формат email" else null
    }
}
