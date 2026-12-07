plugins {
    alias(libs.plugins.convention.cmp.feature)
}

kotlin {
    android {
        namespace = "com.example.nutrisport.categories"
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(projects.feature.adminPanel)
                implementation(libs.kotlinx.serialization)
            }
        }
    }
}
