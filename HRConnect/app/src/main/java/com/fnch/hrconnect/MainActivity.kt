package com.fnch.hrconnect

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.fnch.hrconnect.common.AppLogger
import com.fnch.hrconnect.presentation.navigation.HrConnectApp

/**
 * Описание назначения класса: Главная Activity приложения HR Connect с логированием жизненного цикла.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppLogger.info("MainActivity", "onCreate", "Инициализация приложения HR Connect")
        setContent {
            HrConnectApp(appContext = applicationContext)
        }
    }

    override fun onStart() {
        super.onStart()
        AppLogger.debug("MainActivity", "onStart", "Activity переходит в видимое состояние")
    }

    override fun onResume() {
        super.onResume()
        AppLogger.debug("MainActivity", "onResume", "Activity активна")
    }

    override fun onPause() {
        super.onPause()
        AppLogger.debug("MainActivity", "onPause", "Activity приостановлена")
    }

    override fun onStop() {
        super.onStop()
        AppLogger.debug("MainActivity", "onStop", "Activity скрыта")
    }

    override fun onDestroy() {
        super.onDestroy()
        AppLogger.info("MainActivity", "onDestroy", "Уничтожение Activity")
    }
}
