pluginManagement {
    repositories {
        google()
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

rootProject.name = "RouteReady"

includeBuild("build-logic")

include(
    ":app",
    ":composition",
    ":core:domain",
    ":core:data",
    ":core:designsystem",
    ":core:navigation",
    ":core:testtags",
    ":feature:onboarding",
)
