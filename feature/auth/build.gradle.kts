plugins {
    alias(libs.plugins.convention.cmp.feature)
}

kotlin {
    android {
        namespace = "com.example.nutrisport.auth"
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(libs.auth.kmp)
                implementation(libs.auth.firebase.kmp)
                implementation(libs.messagebar.kmp)
                implementation(libs.bundles.lifecycle.bundle)
            }
        }
    }
}
