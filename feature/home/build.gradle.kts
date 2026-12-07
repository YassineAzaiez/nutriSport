plugins {
    alias(libs.plugins.convention.cmp.feature)
}

kotlin {
    android {
        namespace = "com.example.nutrisport.home"
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(libs.firebase.firestore)
                implementation(libs.auth.firebase.kmp)
                implementation(libs.kotlinx.serialization)
            }
        }
    }
}
