pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

// Автоматически пробрасываем local.properties в подключённые библиотеки при открытии на другом ПК.
val rootLocalProps = File(rootDir, "local.properties")
listOf("../UIKit/local.properties", "../NetLib/local.properties").forEach { relPath ->
    val targetProps = File(rootDir, relPath)
    if (rootLocalProps.exists() && !targetProps.exists()) {
        rootLocalProps.copyTo(targetProps)
    }
}

rootProject.name = "HRConnect"
include(":app")
includeBuild("../UIKit")
includeBuild("../NetLib")
