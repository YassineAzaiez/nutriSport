plugins {
    alias(libs.plugins.convention.cmp.feature)
}

kotlin {
    android {
        namespace = "com.example.nutrisport.adminPanel"
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(libs.messagebar.kmp)
                implementation(libs.auth.firebase.kmp)
                implementation(libs.firebase.storage)
                implementation(libs.firebase.firestore)
                implementation(libs.kotlinx.serialization)
            }
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.ktor.android.client)
        }
        iosMain.dependencies {
            implementation(libs.ktor.darwin.client)
        }
    }
}

compose.resources {
    publicResClass = true
}
