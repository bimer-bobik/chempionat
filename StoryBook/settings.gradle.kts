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
val uiKitLocalProps = File(rootDir, "../UIKit/local.properties")
if (rootLocalProps.exists() && !uiKitLocalProps.exists()) {
    rootLocalProps.copyTo(uiKitLocalProps)
}

rootProject.name = "StoryBook"
include(":app")
includeBuild("../UIKit")
