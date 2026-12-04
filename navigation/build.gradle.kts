plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.android.lint)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.serialization)
}

kotlin {

    android {
        namespace = "com.example.navigation"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()

        withHostTestBuilder {
        }

        withDeviceTestBuilder {
            sourceSetTreeName = "test"
        }.configure {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }

    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "navigation"
            isStatic = true
        }
    }


    sourceSets {
        commonMain {
            dependencies {
                implementation(libs.bundles.navigation.bundle)
                implementation(libs.bundles.compose)
                implementation(libs.compose.resources)
                implementation(libs.kotlinx.serialization)
                implementation(projects.feature.auth)
                implementation(projects.feature.home)
                implementation(projects.feature.profile)
                implementation(projects.feature.adminPanel)
                implementation(projects.feature.cart)
                implementation(projects.feature.categories)
                implementation(projects.core.di)
                implementation(projects.core.domain)
                implementation(projects.core.systemDesign)
                implementation(libs.koin.core)

            }
        }

        commonTest {
            dependencies {
                implementation(libs.kotlin.test)
            }
        }

        androidMain {
            dependencies {
            }
        }

        getByName("androidDeviceTest") {
            dependencies {
                implementation(libs.androidx.core)
                implementation(libs.androidx.junit)
                implementation(libs.androidx.runner)
            }
        }

        iosMain {
            dependencies {

            }
        }
    }

}
