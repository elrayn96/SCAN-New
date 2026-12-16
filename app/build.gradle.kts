
plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.intellectus.scwn"
    compileSdk = 36

    ndkVersion = "30.0.16248370"

    defaultConfig {
        applicationId = "com.intellectus.scwn"
        minSdk = 26
        targetSdk = 36

        versionCode = 1
        versionName = "0.0.1-alpha"

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"

        ndk {
            abiFilters += listOf(
                "armeabi-v7a",
                "arm64-v8a"
            )
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "4.1.2"
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(
            org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
        )
    }
}

dependencies {
    listOf("core", "camera2", "lifecycle", "view").forEach { component ->
        implementation("androidx.camera:camera-$component:1.4.2")
    }
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}
