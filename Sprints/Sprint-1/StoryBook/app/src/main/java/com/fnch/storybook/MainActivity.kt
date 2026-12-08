package com.fnch.storybook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.fnch.uikit.common.HrLogger
import com.fnch.uikit.theme.HrTheme

/**
 * Описание назначения класса: Главная Activity приложения StoryBook для визуальной демонстрации всех компонентов и состояний UIKit.
 * Дата создания: 07-12-2026
 * Автор создания: Участник
 */
class MainActivity : ComponentActivity() {
    companion object {
        private const val TAG = "MainActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        HrLogger.info(TAG, "onCreate", "Инициализация экрана StoryBook")
        enableEdgeToEdge()
        setContent {
            HrTheme {
                StoryBookScreen()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        HrLogger.info(TAG, "onStart", "Экран StoryBook стал видимым")
    }

    override fun onResume() {
        super.onResume()
        HrLogger.info(TAG, "onResume", "Экран StoryBook активен")
    }

    override fun onPause() {
        super.onPause()
        HrLogger.info(TAG, "onPause", "Экран StoryBook приостановлен")
    }

    override fun onStop() {
        super.onStop()
        HrLogger.info(TAG, "onStop", "Экран StoryBook скрыт")
    }

    override fun onDestroy() {
        super.onDestroy()
        HrLogger.info(TAG, "onDestroy", "Экран StoryBook уничтожен")
    }
}
