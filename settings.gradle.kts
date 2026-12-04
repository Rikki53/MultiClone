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
    // Katalog "libs" otomatis dimuat Gradle dari gradle/libs.versions.toml.
    // Jangan buat manual dengan from() lagi — Gradle akan error
    // "you can only call the 'from' method a single time".
}
rootProject.name = "MultiClone"
include(":app")
