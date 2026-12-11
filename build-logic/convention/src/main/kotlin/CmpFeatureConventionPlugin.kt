import com.example.nutrisport.convention.library
import com.example.nutrisport.convention.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.project

class CmpFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply(pluginId("convention-cmp-library"))
            pluginManager.apply(pluginId("serialization"))

            dependencies {
                "commonMainImplementation"(project(":core:domain"))
                "commonMainImplementation"(project(":core:data"))
                "commonMainImplementation"(project(":core:systemDesign"))
                "commonMainImplementation"(library("koin-compose-viewmodel"))
                "commonMainImplementation"(library("compose-resources"))

                "commonTestImplementation"(library("kotlinx-coroutines-test"))
                "commonTestImplementation"(library("turbine"))
                "commonTestImplementation"(library("assertk"))
            }
        }
    }
}
