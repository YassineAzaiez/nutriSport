import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.android.lint)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.serialization)
}

kotlin {

    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "cart"
            isStatic = true
        }
    }

    android {
        namespace = "com.example.nutrisport.cart"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()


        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
        androidResources {
            enable = true
        }
        withHostTest {
            isIncludeAndroidResources = true
        }
        withDeviceTestBuilder {
            sourceSetTreeName = "test"
        }.configure {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(projects.core.domain)
                implementation(projects.core.data)
                implementation(projects.core.systemDesign)
                implementation(projects.core.di)
                implementation(projects.feature.adminPanel)
                implementation(projects.feature.profile)
                implementation(libs.koin.compose.viewmodel)
                implementation(libs.compose.resources)
                implementation(libs.messagebar.kmp)
                implementation(libs.firebase.firestore)
                implementation(libs.auth.firebase.kmp)
                implementation(libs.kotlinx.serialization)
            }
        }
    }
}
dependencies {
    androidRuntimeClasspath(libs.compose.ui.tooling)

}
