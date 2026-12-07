plugins {
    alias(libs.plugins.convention.cmp.feature)
}

kotlin {
    android {
        namespace = "com.example.nutrisport.profile"
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(libs.messagebar.kmp)
                implementation(libs.auth.firebase.kmp)
            }
        }
    }
}
