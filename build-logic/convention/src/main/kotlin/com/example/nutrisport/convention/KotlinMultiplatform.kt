package com.example.nutrisport.convention

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

/** Targets shared by every KMP library module. Each module still declares its own namespace. */
internal fun Project.configureKotlinMultiplatform() {
    tasks.withType<KotlinCompile>().configureEach {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    extensions.configure<KotlinMultiplatformExtension> {
        iosArm64()
        iosSimulatorArm64()

        extensions.configure<KotlinMultiplatformAndroidLibraryExtension> {
            compileSdk = intVersion("android-compileSdk")
            minSdk = intVersion("android-minSdk")

            withHostTest {
                isIncludeAndroidResources = true
            }
            withDeviceTestBuilder {
                sourceSetTreeName = "test"
            }.configure {
                instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
            }
        }
    }
}
