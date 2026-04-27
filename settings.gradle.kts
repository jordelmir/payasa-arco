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

rootProject.name = "Payasa Arco"
include(":app")
include(":core:core-ui")
include(":core:core-data")
include(":core:core-domain")
include(":core:core-database")
include(":core:core-network")
include(":core:core-media")
include(":feature:feature-library")
include(":feature:feature-player")
include(":feature:feature-lyrics")
include(":feature:feature-stats")
include(":feature:feature-widget")
