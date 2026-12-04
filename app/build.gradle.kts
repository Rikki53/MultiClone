plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.tonvix.multiclone"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.tonvix.multiclone"
        minSdk = 26
        // v1.0.2: targetSdk 28 adalah SYARAT engine BlackBox — NewBlackbox
        // sendiri menargetkan 28 dan hook hidden-API-nya mengandalkannya.
        // Konsekuensi: sideload-only, tidak akan pernah ke Play Store.
        // (Keputusan user, 4 Des 2026.)
        targetSdk = 28
        versionCode = 3
        versionName = "1.0.2"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    splits {
        abi {
            // HP target arm64 — APK per-ABI supaya ukuran tetap kecil
            // (engine membawa .so native; universal APK jadi besar).
            isEnable = true
            reset()
            include("arm64-v8a")
            isUniversalApk = false
        }
    }

    lint {
        // targetSdk 28 memang di bawah syarat Play Store — sengaja
        // (lihat targetSdk di atas), jadi abaikan peringatan ini.
        disable += "ExpiredTargetSdkVersion"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
        jniLibs {
            // Engine Bcore memakai legacy packaging untuk libblackbox.so —
            // samakan supaya engine menemukan .so-nya seperti yang diharapkan.
            useLegacyPackaging = true
        }
    }
    // arm64 dulu saat iterasi (HP target: Redmi Note 12 Pro 5G, arm64).
    // APK universal hanya untuk rilis akhir.
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons.extended)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)

    // Engine virtual penuh (BlackBox / NewBlackbox) — WAJIB sejak v1.0.2.
    // AAR Bcore + JAR black-reflection dibangun di CI dari repo NewBlackbox
    // (lihat .github/workflows/build.yml) dan ditaruh di app/libs/.
    // Tanpa keduanya di folder ini, build GAGAL (direct call ke BlackBoxCore).
    // Build lokal: jalankan tools/build-bcore.sh atau ikuti
    // docs/engine/BLACKBOX_INTEGRATION.md. AAR tidak di-commit (.gitignore).
    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.aar", "*.jar"))))

    // Dependensi transitif Bcore (AAR tidak membawanya — lihat
    // gradle/libs.versions.toml). Tanpa ini R8/lint gagal di kelas
    // me.weishu.reflection.Reflection dan top.niunaijun.blackreflection.*.
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.material)
    implementation(libs.toml4j)
    implementation(libs.free.reflection)

    testImplementation(libs.junit)
}
