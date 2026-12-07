plugins {
    alias(libs.plugins.convention.kmp.library)
}

kotlin {
    android {
        namespace = "com.example.di"
    }

    sourceSets {
        commonMain {
            dependencies {
                api(libs.bundles.koin.bundle)
                api(projects.core.data)
            }
        }
    }
}
