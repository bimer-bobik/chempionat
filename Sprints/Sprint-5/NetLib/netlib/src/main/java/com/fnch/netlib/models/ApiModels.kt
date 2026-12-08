package com.fnch.netlib.models

import com.google.gson.annotations.SerializedName

/**
 * Описание назначения класса: DTO-модели запросов и ответов для всех 27 эндпоинтов API.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */

data class AuthRequestDto(
    val email: String,
    val password: String,
)

data class RegisterRequestDto(
    val firstName: String,
    val lastName: String,
    val email: String,
    val password: String,
    val confirmPassword: String,
)

data class AuthResponseDto(
    val token: String,
    val user: UserProfileDto? = null,
)

data class UserProfileDto(
    val id: String,
    val firstName: String? = null,
    val lastName: String? = null,
    val email: String,
    val role: String = "Recruiter",
)

data class VacancyDto(
    val id: String = "",
    val title: String,
    val department: String? = null,
    val openDate: String? = null,
    val position: String? = null,
    val salary: String? = null,
    val isPublic: Boolean = false,
    val requiredCount: Int = 1,
    val experience: String? = null,
    val city: String? = null,
    val status: String = "Active",
    val applicantsCount: Int = 0,
    val description: String? = null,
    val conditions: String? = null,
    val requirements: String? = null,
    val technicalQuestions: String? = null,
    val testTask: String? = null,
    val hrManagerId: String? = null,
    val phone: String? = null,
    val email: String? = null,
    val responsible: String? = null,
    val files: List<VacancyFileDto> = emptyList(),
)

data class VacancyFileDto(
    val id: String = "",
    val name: String,
    val sizeBytes: Long = 0L,
    val url: String? = null,
)

data class ShortItemDto(
    val id: String,
    val name: String,
)

data class DictionaryItemDto(
    val id: String,
    val title: String,
)

data class ApplicantListFilterDto(
    val page: Int = 1,
    val pageSize: Int = 50,
    val search: String? = null,
)

data class ApplicantDto(
    val id: String,
    val fullName: String,
    val desiredPosition: String? = null,
    val status: String? = null,
    val city: String? = null,
    val phone: String? = null,
    val email: String? = null,
    val avatarUrl: String? = null,
)

data class EmployeeDto(
    val id: String,
    val fullName: String,
    val email: String? = null,
    val phone: String? = null,
    val position: String? = null,
)

data class CandidateCardDto(
    val cardId: String,
    val fullName: String,
    val vacancyTitle: String,
    val createdAt: String? = null,
    val status: String? = null,
    val city: String? = null,
    val direction: String? = null,
    val avatarUrl: String? = null,
    val hrId: String? = null,
    val comment: String? = null,
)

data class CommentDto(
    val comment: String,
)

data class UpdateHrDto(
    val hrId: String?,
)

data class UpdateStatusDto(
    @SerializedName("applicantId")
    val applicantId: String,
    val statusId: String,
)

data class RemoveCardDto(
    val statusId: String,
)
