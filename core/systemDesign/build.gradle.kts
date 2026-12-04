plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.android.lint)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "systemDesign"
            isStatic = true
        }
    }

    android {
        namespace = "com.example.systemdesign"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()

        withHostTestBuilder {
        }
        androidResources {
            enable = true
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
                api(libs.bundles.compose)
                implementation(libs.compose.resources)
                implementation(projects.core.domain)
                api(libs.coil3)
                api(libs.coil3.compose)
                api(libs.coil3.compose.core)
                api(libs.coil3.network.ktor)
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
dependencies {
    androidRuntimeClasspath(libs.compose.ui.tooling)
}
compose.resources {
    publicResClass = true
}
