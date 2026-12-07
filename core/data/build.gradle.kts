plugins {
    alias(libs.plugins.convention.kmp.library)
    alias(libs.plugins.serialization)
}

kotlin {
    android {
        namespace = "com.example.data"
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(projects.core.domain)
                implementation(libs.koin.core)
                implementation(libs.firebase.firestore)
                implementation(libs.firebase.storage)
                implementation(libs.auth.firebase.kmp)
                api(libs.kotlinx.serialization)
                api(libs.androidx.datastore.preferences)
                api(libs.androidx.datastore)
                api(libs.okio)
            }
        }
        androidMain.dependencies {
            implementation(libs.koin.android)
        }
    }
}
