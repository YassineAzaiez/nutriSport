import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Architecture rules for the whole project. Test code only: no module depends on this one.
plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.convention.ktlint)
    alias(libs.plugins.convention.detekt)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    testImplementation(libs.konsist)
    testImplementation(libs.kotlin.test)
}

tasks.test {
    systemProperty("project.root", rootDir.absolutePath)
    // The rules read other modules' files, which Gradle does not track as inputs of this task.
    outputs.upToDateWhen { false }
}
