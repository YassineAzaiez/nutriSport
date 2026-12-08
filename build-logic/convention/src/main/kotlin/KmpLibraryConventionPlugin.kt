import com.example.nutrisport.convention.configureKotlinMultiplatform
import com.example.nutrisport.convention.library
import com.example.nutrisport.convention.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

class KmpLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply(pluginId("kotlinMultiplatform"))
            pluginManager.apply(pluginId("androidMultiplatformLibrary"))
            pluginManager.apply(pluginId("android-lint"))
            pluginManager.apply(pluginId("convention-ktlint"))
            pluginManager.apply(pluginId("convention-detekt"))

            configureKotlinMultiplatform()

            dependencies {
                "commonTestImplementation"(library("kotlin-test"))
                "androidDeviceTestImplementation"(library("androidx-core"))
                "androidDeviceTestImplementation"(library("androidx-junit"))
                "androidDeviceTestImplementation"(library("androidx-runner"))
            }
        }
    }
}
