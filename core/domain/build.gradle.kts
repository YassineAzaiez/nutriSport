plugins {
    alias(libs.plugins.convention.kmp.library)
    alias(libs.plugins.serialization)
}

kotlin {
    android {
        namespace = "com.example.domain"
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(libs.kotlin.stdlib)
                implementation(libs.kotlinx.serialization)
                implementation(libs.kotlinx.coroutines.core)
            }
        }
    }
}
