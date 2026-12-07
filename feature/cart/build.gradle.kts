plugins {
    alias(libs.plugins.convention.cmp.feature)
}

kotlin {
    android {
        namespace = "com.example.nutrisport.cart"
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(projects.feature.adminPanel)
                implementation(projects.feature.profile)
                implementation(libs.messagebar.kmp)
                implementation(libs.firebase.firestore)
                implementation(libs.auth.firebase.kmp)
                implementation(libs.kotlinx.serialization)
            }
        }
    }
}
