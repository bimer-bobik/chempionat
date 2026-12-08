package com.fnch.uikit

import com.fnch.uikit.common.HrLogger
import com.fnch.uikit.components.avatar.extractAvatarInitials
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Описание назначения класса: Модульные тесты базовых утилит библиотеки UIKit.
 * Дата создания: 07-12-2026
 * Автор создания: Участник
 */
class UiKitUnitTest {

    @Test
    fun `formatMessage formats log according to specification`() {
        val formatted = HrLogger.formatMessage("HrButton", "Нажатие", "Primary")
        assertEquals("[HrButton]: Нажатие — Primary", formatted)
    }

    @Test
    fun `extractAvatarInitials handles full name single word and blank`() {
        assertEquals("ER", extractAvatarInitials("Elena Rodriguez"))
        assertEquals("PD", extractAvatarInitials("Product"))
        assertEquals("?", extractAvatarInitials("   "))
    }
}
