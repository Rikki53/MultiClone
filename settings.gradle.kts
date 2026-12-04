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
        // FreeReflection (com.github.tiann) hanya ada di JitPack.
        maven { url = uri("https://jitpack.io") }
    }
    // Katalog "libs" otomatis dimuat Gradle dari gradle/libs.versions.toml.
    // Jangan buat manual dengan from() lagi — Gradle akan error
    // "you can only call the 'from' method a single time".
}
rootProject.name = "MultiClone"
include(":app")
