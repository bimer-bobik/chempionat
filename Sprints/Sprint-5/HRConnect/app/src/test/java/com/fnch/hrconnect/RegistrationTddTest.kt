package com.fnch.hrconnect

import com.fnch.hrconnect.domain.model.RegistrationForm
import com.fnch.hrconnect.domain.model.RegistrationResult
import com.fnch.hrconnect.domain.repository.RegistrationRepository
import com.fnch.hrconnect.domain.usecase.RegisterUseCase
import com.fnch.hrconnect.domain.validation.RegistrationValidator
import com.fnch.hrconnect.presentation.registration.RegistrationController
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Описание назначения класса: Модульные TDD-тесты экрана регистрации (Модуль Е: 7 обязательных сценариев).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
class RegistrationTddTest {

    private val validator = RegistrationValidator()

    @Test
    fun `1_emailValidation_acceptsValidLowercaseAndRejectsInvalid`() {
        assertTrue(validator.isEmailValid("ivan.petrov1@company.ru"))
        assertTrue(validator.isEmailValid("hr2026@mail.com"))
        assertFalse(validator.isEmailValid("Ivan@company.ru"))
        assertFalse(validator.isEmailValid("invalid-email"))
        assertFalse(validator.isEmailValid("user@domain"))
        assertFalse(validator.isEmailValid(""))
    }

    @Test
    fun `2_passwordValidation_requiresMinimum8Characters`() {
        assertTrue(validator.isPasswordValid("12345678"))
        assertTrue(validator.isPasswordValid("SecurePass!2026"))
        assertFalse(validator.isPasswordValid("1234567"))
        assertFalse(validator.isPasswordValid(""))
    }

    @Test
    fun `3_confirmPasswordValidation_matchesOriginalPassword`() {
        assertTrue(validator.isConfirmPasswordValid("Pass1234", "Pass1234"))
        assertFalse(validator.isConfirmPasswordValid("Pass1234", "Pass1235"))
        assertFalse(validator.isConfirmPasswordValid("Pass1234", ""))
    }

    @Test
    fun `4_emailErrorMessage_shownForInvalidEmail`() {
        val controller = createController(RegistrationResult.Success)
        controller.onEmailChanged("INVALID@MAIL")
        assertNotNull(controller.state.emailError)
        assertTrue(controller.state.emailError!!.contains("email", ignoreCase = true))

        controller.onEmailChanged("valid.user@mail.ru")
        assertNull(controller.state.emailError)
    }

    @Test
    fun `5_passwordErrorMessage_shownForShortPassword`() {
        val controller = createController(RegistrationResult.Success)
        controller.onPasswordChanged("12345")
        assertNotNull(controller.state.passwordError)
        assertTrue(controller.state.passwordError!!.contains("8"))

        controller.onPasswordChanged("12345678")
        assertNull(controller.state.passwordError)
    }

    @Test
    fun `6_successfulRegistration200_navigatesToAuthorizationScreen`() {
        val controller = createController(RegistrationResult.Success)
        fillValidForm(controller)

        assertTrue(controller.state.isSubmitEnabled)
        controller.submit()

        assertTrue(controller.state.navigateToAuth)
        assertNull(controller.state.generalError)
    }

    @Test
    fun `7_conflictRegistration409_showsErrorAndDoesNotNavigate`() {
        val controller = createController(
            RegistrationResult.Conflict("Пользователь с таким email уже зарегистрирован")
        )
        fillValidForm(controller)

        controller.submit()

        assertFalse(controller.state.navigateToAuth)
        assertEquals("Пользователь с таким email уже зарегистрирован", controller.state.generalError)
    }

    private fun createController(result: RegistrationResult): RegistrationController {
        val fakeRepo = object : RegistrationRepository {
            override fun register(form: RegistrationForm): RegistrationResult = result
        }
        return RegistrationController(
            registerUseCase = RegisterUseCase(fakeRepo, validator),
            validator = validator,
        )
    }

    private fun fillValidForm(controller: RegistrationController) {
        controller.onFirstNameChanged("Иван")
        controller.onLastNameChanged("Петров")
        controller.onEmailChanged("ivan.petrov@company.ru")
        controller.onPasswordChanged("Secure1234")
        controller.onConfirmPasswordChanged("Secure1234")
        controller.onTermsChanged(true)
    }
}
