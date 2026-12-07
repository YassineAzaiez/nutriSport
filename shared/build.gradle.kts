import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.serialization)
    alias(libs.plugins.build.config)
}

// Read from local.properties (git-ignored), or from the environment on CI.
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}
val authWebClientId: String = localProperties.getProperty("AUTH_WEB_CLIENT_ID")
    ?: System.getenv("AUTH_WEB_CLIENT_ID")
    ?: ""

buildConfig {
    buildConfigField(
        "string",
        "AUTH_WEB_CLIENT_ID",
        "\"$authWebClientId\""
    )
}

kotlin {

    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }

    android {
        namespace = "com.example.nutrisport.shared"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()

        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
        androidResources {
            enable = true
        }
        withHostTest {
            androidResources.enable = true
            isIncludeAndroidResources = true
        }
        withDeviceTestBuilder {
            sourceSetTreeName = "test"
        }.configure {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }

    sourceSets {
        androidMain.dependencies {

            implementation(libs.ktor.android.client)
            implementation(project.dependencies.platform(libs.firebase.bom))
            implementation(libs.koin.android)
        }
        iosMain.dependencies {
            implementation(libs.ktor.darwin.client)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        commonMain.dependencies {

            implementation(libs.kotlinx.serialization)
            implementation(libs.bundles.ktor.bundle)
            implementation(libs.bundles.navigation.bundle)
            implementation(libs.bundles.compose)
            implementation(libs.compose.resources)
            implementation(projects.core.domain)
            implementation(projects.feature.auth)
            implementation(projects.feature.home)
            implementation(projects.feature.profile)
            implementation(projects.feature.adminPanel)
            implementation(projects.feature.cart)
            implementation(projects.feature.categories)
            implementation(libs.auth.kmp)
            implementation(libs.auth.firebase.kmp)
            implementation(projects.core.systemDesign)
            implementation(projects.core.data)
            implementation(projects.core.di)
            api(libs.bundles.koin.bundle)
            api(libs.bundles.coil.bundle)
            api(libs.bundles.settings.bundle)
            api(libs.bundles.firebase.bundle)
            api(libs.kmp.notifier)



        }
    }


}

dependencies {
    androidRuntimeClasspath(libs.compose.ui.tooling)
}