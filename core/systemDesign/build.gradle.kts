plugins {
    alias(libs.plugins.convention.cmp.library)
}

kotlin {
    android {
        namespace = "com.example.systemdesign"
    }

    sourceSets {
        commonMain {
            dependencies {
                api(libs.bundles.compose)
                implementation(libs.compose.resources)
                implementation(projects.core.domain)
                api(libs.coil3)
                api(libs.coil3.compose)
                api(libs.coil3.compose.core)
                api(libs.coil3.network.ktor)
            }
        }
    }
}

compose.resources {
    publicResClass = true
}
