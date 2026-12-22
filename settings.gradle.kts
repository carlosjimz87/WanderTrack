pluginManagement {
    repositories {
        if (System.getenv("CI_MAVEN_MIRROR") == "true") {
            maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2") }
            maven { url = uri("https://repo1.maven.org/maven2") }
        }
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
        if (System.getenv("CI_MAVEN_MIRROR") == "true") {
            maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2") }
            maven { url = uri("https://repo1.maven.org/maven2") }
        }
        google()
        mavenCentral()
    }
}

rootProject.name = "WanderTrack"
include(":app", ":core:designsystem", ":benchmark")
